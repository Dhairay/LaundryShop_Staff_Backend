package in.laundryshop.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.laundryshop.common.dto.PageResponse;
import in.laundryshop.common.enums.*;
import in.laundryshop.common.event.OrderCreatedEvent;
import in.laundryshop.common.event.OrderReadyEvent;
import in.laundryshop.common.exception.ResourceNotFoundException;
import in.laundryshop.common.utils.OrderNumberGenerator;
import in.laundryshop.common.utils.PhoneValidator;
import in.laundryshop.order.dto.*;
import in.laundryshop.order.engine.NearestBranchResolver;
import in.laundryshop.order.engine.OrderStateMachineEngine;
import in.laundryshop.order.entity.OrderEntity;
import in.laundryshop.order.entity.OrderItemEntity;
import in.laundryshop.order.entity.OrderOutboxEventEntity;
import in.laundryshop.order.entity.OrderStatusHistoryEntity;
import in.laundryshop.order.repository.OrderOutboxRepository;
import in.laundryshop.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderOutboxRepository outboxRepository;
    private final OrderStateMachineEngine stateMachineEngine;
    private final ObjectMapper objectMapper;
    private final JdbcTemplate jdbcTemplate;
    private final NearestBranchResolver nearestBranchResolver;
    private final CouponService couponService;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest req, String branchId, String operatorUsername) {
        String effectiveBranch = branchId != null ? branchId : "BRANCH-001";
        String operator = operatorUsername != null ? operatorUsername : "SYSTEM";
        String orderNum = OrderNumberGenerator.generateOrderNumber();

        // 1. Calculate financial totals from snapshot items
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemRequest itemReq : req.getItems()) {
            BigDecimal lineTotal = itemReq.getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            subtotal = subtotal.add(lineTotal);
        }

        BigDecimal discount = req.getDiscountAmount() != null ? req.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal delivery = req.getDeliveryCharge() != null ? req.getDeliveryCharge() : BigDecimal.ZERO;
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.05)); // 5% GST standard for laundry services in India
        BigDecimal total = subtotal.subtract(discount).add(tax).add(delivery);

        OrderStatus initialStatus = req.isPickupRequired() ? OrderStatus.ORDER_CREATED : OrderStatus.RECEIVED;

        OrderEntity order = OrderEntity.builder()
                .orderNumber(orderNum)
                .branchId(effectiveBranch)
                .customerId(req.getCustomerId())
                .customerName(req.getCustomerName() != null ? req.getCustomerName() : "Walk-in Guest")
                .customerPhone(PhoneValidator.normalize(req.getCustomerPhone()))
                .customerType(req.getCustomerType() != null ? req.getCustomerType() : CustomerType.WALK_IN_CUSTOMER)
                .orderSource(req.getOrderSource() != null ? req.getOrderSource() : OrderSource.ADMIN)
                .currentStatus(initialStatus)
                .paymentStatus(PaymentStatus.PENDING)
                .pickupRequired(req.isPickupRequired())
                .dropRequired(req.isDropRequired())
                .pickupAddressText(req.getPickupAddress())
                .dropAddressText(req.getDropAddress())
                .subtotal(subtotal)
                .discountAmount(discount)
                .couponCode(req.getCouponCode())
                .taxAmount(tax)
                .deliveryCharge(delivery)
                .totalAmount(total)
                .internalNotes(req.getInternalNotes())
                .specialInstructions(req.getSpecialInstructions())
                .createdBy(operator)
                .updatedBy(operator)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        // 2. Persist Order Items with captured price snapshot
        for (OrderItemRequest itemReq : req.getItems()) {
            BigDecimal lineTotal = itemReq.getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            OrderItemEntity itemEntity = OrderItemEntity.builder()
                    .order(order)
                    .serviceId(itemReq.getServiceId())
                    .categoryNameSnapshot(itemReq.getCategoryName())
                    .itemNameSnapshot(itemReq.getItemName())
                    .serviceTypeSnapshot(itemReq.getServiceType())
                    .unitPriceSnapshot(itemReq.getUnitPrice())
                    .quantity(itemReq.getQuantity())
                    .subtotal(lineTotal)
                    .notes(itemReq.getNotes())
                    .build();
            order.getItems().add(itemEntity);
        }

        // 3. Persist Initial Status History
        OrderStatusHistoryEntity history = OrderStatusHistoryEntity.builder()
                .order(order)
                .previousStatus(null)
                .newStatus(initialStatus)
                .remarks("Order created via " + order.getOrderSource().name())
                .changedBy(operator)
                .build();
        order.getStatusHistory().add(history);

        OrderEntity saved = orderRepository.save(order);

        if (req.getCouponCode() != null && !req.getCouponCode().isBlank()) {
            couponService.recordUsage(req.getCouponCode(), saved.getId(), saved.getOrderNumber(), saved.getCustomerId(), saved.getCustomerPhone(), saved.getDiscountAmount());
        }

        // 4. Transactional Outbox Event for async notification / delivery dispatch
        saveOutboxEvent("ORDER", saved.getId().toString(), "OrderCreatedEvent",
                OrderCreatedEvent.builder()
                        .orderId(saved.getId())
                        .orderNumber(saved.getOrderNumber())
                        .branchId(saved.getBranchId())
                        .customerId(saved.getCustomerId())
                        .customerName(saved.getCustomerName())
                        .customerPhone(saved.getCustomerPhone())
                        .customerType(saved.getCustomerType())
                        .orderSource(saved.getOrderSource())
                        .totalAmount(saved.getTotalAmount())
                        .pickupRequired(saved.isPickupRequired())
                        .dropRequired(saved.isDropRequired())
                        .pickupAddress(saved.getPickupAddressText())
                        .dropAddress(saved.getDropAddressText())
                        .build());

        return toOrderResponse(saved);
    }

    @Transactional
    public OrderResponse createWalkInOrder(WalkInOrderRequest req, String branchId, String operatorUsername) {
        CreateOrderRequest createReq = CreateOrderRequest.builder()
                .customerId(UUID.randomUUID()) // generated or existing
                .customerName(req.getCustomerName() != null ? req.getCustomerName() : "Counter Guest")
                .customerPhone(req.getCustomerPhone() != null ? req.getCustomerPhone() : "+919999999999")
                .customerType(CustomerType.WALK_IN_CUSTOMER)
                .orderSource(OrderSource.WALK_IN)
                .pickupRequired(false)
                .dropRequired(false)
                .discountAmount(req.getDiscountAmount())
                .couponCode(req.getCouponCode())
                .internalNotes(req.getInternalNotes())
                .items(req.getItems())
                .build();

        OrderResponse res = createOrder(createReq, branchId, operatorUsername);

        if (req.isImmediatePaid()) {
            updateStatus(res.getId(), new UpdateStatusRequest(OrderStatus.RECEIVED, "Paid at counter via " + req.getPaymentMethod(), PaymentStatus.PAID), operatorUsername);
            return getOrderById(res.getId());
        }

        return res;
    }

    @Transactional
    public OrderResponse updateStatus(UUID orderId, UpdateStatusRequest req, String operatorUsername) {
        String operator = operatorUsername != null ? operatorUsername : "SYSTEM";
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        OrderStatus previousStatus = order.getCurrentStatus();
        OrderStatus targetStatus = req.getTargetStatus();

        // Strict state machine validation
        stateMachineEngine.validateTransition(order, targetStatus);

        order.setCurrentStatus(targetStatus);
        if (req.getUpdatePaymentStatus() != null) {
            order.setPaymentStatus(req.getUpdatePaymentStatus());
        }
        order.setUpdatedBy(operator);

        OrderStatusHistoryEntity history = OrderStatusHistoryEntity.builder()
                .order(order)
                .previousStatus(previousStatus)
                .newStatus(targetStatus)
                .remarks(req.getRemarks() != null ? req.getRemarks() : "Status updated to " + targetStatus.name())
                .changedBy(operator)
                .build();
        order.getStatusHistory().add(history);

        OrderEntity saved = orderRepository.save(order);

        // If moved to READY, publish OrderReadyEvent for Payment Link & WhatsApp notification
        if (targetStatus == OrderStatus.READY) {
            saveOutboxEvent("ORDER", saved.getId().toString(), "OrderReadyEvent",
                    OrderReadyEvent.builder()
                            .orderId(saved.getId())
                            .orderNumber(saved.getOrderNumber())
                            .branchId(saved.getBranchId())
                            .customerId(saved.getCustomerId())
                            .customerName(saved.getCustomerName())
                            .customerPhone(saved.getCustomerPhone())
                            .customerType(saved.getCustomerType())
                            .amountPayable(saved.getTotalAmount())
                            .dropRequired(saved.isDropRequired())
                            .dropAddress(saved.getDropAddressText())
                            .build());
        }

        return toOrderResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID id) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
        return toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getByOrderNumber(String orderNumber) {
        OrderEntity order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "orderNumber", orderNumber));
        return toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> searchOrders(
            String branchId, OrderStatus status, PaymentStatus paymentStatus, String query, Pageable pageable) {
        Page<OrderEntity> page = orderRepository.searchOrders(branchId, status, paymentStatus, query, pageable);
        List<OrderResponse> content = page.getContent().stream().map(this::toOrderResponse).collect(Collectors.toList());

        return PageResponse.<OrderResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public DashboardMetricsResponse getDashboardMetrics(String branchId) {
        Instant startOfToday = Instant.now().truncatedTo(ChronoUnit.DAYS);
        long totalOrders = orderRepository.count();
        long processing = orderRepository.countByCurrentStatus(OrderStatus.PROCESSING);
        long ready = orderRepository.countByCurrentStatus(OrderStatus.READY);
        long paymentPending = orderRepository.countByPaymentStatus(PaymentStatus.PENDING);
        long pendingPickups = orderRepository.countByCurrentStatus(OrderStatus.PICKUP_ASSIGNED);
        long pendingDrops = orderRepository.countByCurrentStatus(OrderStatus.DROP_ASSIGNED);
        BigDecimal todayRevenue = orderRepository.calculateRevenueSince(startOfToday);

        return DashboardMetricsResponse.builder()
                .todayOrdersCount(totalOrders)
                .todayRevenue(todayRevenue != null ? todayRevenue : BigDecimal.ZERO)
                .processingCount(processing)
                .readyCount(ready)
                .paymentPendingCount(paymentPending)
                .pendingPickupsCount(pendingPickups)
                .pendingDropsCount(pendingDrops)
                .totalOrdersCount(totalOrders)
                .build();
    }

    private void saveOutboxEvent(String aggregateType, String aggregateId, String eventType, Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            outboxRepository.save(OrderOutboxEventEntity.builder()
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .eventType(eventType)
                    .payloadJson(json)
                    .status("PENDING")
                    .build());
        } catch (Exception e) {
            log.error("Failed to serialize outbox event: {}", eventType, e);
        }
    }

    private OrderResponse toOrderResponse(OrderEntity order) {
        List<OrderItemResponse> items = order.getItems().stream().map(i -> OrderItemResponse.builder()
                .id(i.getId())
                .serviceId(i.getServiceId())
                .categoryName(i.getCategoryNameSnapshot())
                .itemName(i.getItemNameSnapshot())
                .serviceType(i.getServiceTypeSnapshot())
                .unitPrice(i.getUnitPriceSnapshot())
                .quantity(i.getQuantity())
                .subtotal(i.getSubtotal())
                .notes(i.getNotes())
                .build()).collect(Collectors.toList());

        List<OrderStatusHistoryResponse> history = order.getStatusHistory().stream().map(h -> OrderStatusHistoryResponse.builder()
                .id(h.getId())
                .previousStatus(h.getPreviousStatus())
                .newStatus(h.getNewStatus())
                .remarks(h.getRemarks())
                .changedBy(h.getChangedBy())
                .createdAt(h.getCreatedAt())
                .build()).collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .branchId(order.getBranchId())
                .customerId(order.getCustomerId())
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .customerType(order.getCustomerType())
                .orderSource(order.getOrderSource())
                .currentStatus(order.getCurrentStatus())
                .paymentStatus(order.getPaymentStatus())
                .pickupRequired(order.isPickupRequired())
                .dropRequired(order.isDropRequired())
                .pickupAddressText(order.getPickupAddressText())
                .dropAddressText(order.getDropAddressText())
                .subtotal(order.getSubtotal())
                .discountAmount(order.getDiscountAmount())
                .couponCode(order.getCouponCode())
                .taxAmount(order.getTaxAmount())
                .deliveryCharge(order.getDeliveryCharge())
                .totalAmount(order.getTotalAmount())
                .internalNotes(order.getInternalNotes())
                .specialInstructions(order.getSpecialInstructions())
                .createdBy(order.getCreatedBy())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(items)
                .statusHistory(history)
                .build();
    }

    @Transactional
    public Map<String, Object> createOnlineOrder(OnlineOrderRequest req) {
        String customerName = req.getCustomerName() != null && !req.getCustomerName().isBlank()
                ? req.getCustomerName().trim()
                : "Online Guest";
        String customerMobile = req.getCustomerMobile() != null
                ? PhoneValidator.normalize(req.getCustomerMobile())
                : "";

        // 1. Resolve Nearest Branch based on customer coordinates or pincode
        Double lat = null;
        Double lng = null;
        String pincode = null;

        if (req.getPickupAddress() != null) {
            Object latObj = req.getPickupAddress().get("lat");
            if (latObj instanceof Number) lat = ((Number) latObj).doubleValue();
            Object lngObj = req.getPickupAddress().get("lng");
            if (lngObj instanceof Number) lng = ((Number) lngObj).doubleValue();
            Object pinObj = req.getPickupAddress().get("pincode");
            if (pinObj != null) pincode = pinObj.toString();
        }

        NearestBranchResolver.ResolvedBranchResult nearest = nearestBranchResolver.resolveNearestBranch(lat, lng, pincode);
        String assignedBranchId = nearest.getBranchId();

        // 2. Ensure Customer Record exists in customers table
        UUID customerId = syncCustomerRecord(customerName, customerMobile, req.getEmail(), assignedBranchId, req.getPickupAddress());

        // 3. Calculate or read financial amounts
        BigDecimal subtotal = req.getSubtotal() != null ? req.getSubtotal() : BigDecimal.ZERO;
        if (subtotal.compareTo(BigDecimal.ZERO) == 0 && req.getItems() != null) {
            for (OnlineOrderItemDto it : req.getItems()) {
                BigDecimal p = it.getPrice();
                if (p == null || p.compareTo(BigDecimal.ZERO) == 0) {
                    // Fallback standard rate per item/kg if website payload sends 0
                    p = BigDecimal.valueOf(99.00);
                    it.setPrice(p);
                }
                int q = it.getQuantity() != null && it.getQuantity() > 0 ? it.getQuantity() : 1;
                subtotal = subtotal.add(p.multiply(BigDecimal.valueOf(q)));
            }
        }
        BigDecimal discount = req.getDiscount() != null ? req.getDiscount() : BigDecimal.ZERO;
        BigDecimal delivery = req.getDeliveryFee() != null ? req.getDeliveryFee() : (req.getPickupFee() != null ? req.getPickupFee() : BigDecimal.ZERO);
        BigDecimal tax = req.getTax() != null ? req.getTax() : subtotal.multiply(BigDecimal.valueOf(0.05));
        BigDecimal total = req.getTotalAmount() != null && req.getTotalAmount().compareTo(BigDecimal.ZERO) > 0
                ? req.getTotalAmount()
                : subtotal.subtract(discount).add(tax).add(delivery);

        // 4. Format address texts
        String pickupText = formatAddressMap(req.getPickupAddress(), req.getPickupSchedule());
        String dropText = formatAddressMap(req.getDeliveryAddress() != null ? req.getDeliveryAddress() : req.getPickupAddress(), req.getDeliverySchedule());

        String orderNum = OrderNumberGenerator.generateOrderNumber();
        if (req.getId() != null && !req.getId().isBlank() && req.getId().startsWith("#")) {
            orderNum = req.getId();
        }

        OrderEntity order = OrderEntity.builder()
                .orderNumber(orderNum)
                .branchId(assignedBranchId)
                .customerId(customerId)
                .customerName(customerName)
                .customerPhone(customerMobile)
                .customerType(CustomerType.REGISTERED_CUSTOMER)
                .orderSource(OrderSource.CUSTOMER_PORTAL)
                .currentStatus(OrderStatus.ORDER_CREATED)
                .paymentStatus(PaymentStatus.PENDING)
                .pickupRequired(true)
                .dropRequired(true)
                .pickupAddressText(pickupText)
                .dropAddressText(dropText)
                .subtotal(subtotal)
                .discountAmount(discount)
                .couponCode(req.getCouponCode())
                .taxAmount(tax)
                .deliveryCharge(delivery)
                .totalAmount(total)
                .internalNotes(req.getInternalNotes())
                .specialInstructions(req.getSpecialInstructions())
                .createdBy("CUSTOMER_PORTAL")
                .updatedBy("CUSTOMER_PORTAL")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        // 5. Items snapshot
        if (req.getItems() != null) {
            for (OnlineOrderItemDto itemReq : req.getItems()) {
                BigDecimal unitPrice = itemReq.getPrice() != null ? itemReq.getPrice() : BigDecimal.ZERO;
                int qty = itemReq.getQuantity() != null ? itemReq.getQuantity() : 1;
                BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));

                UUID serviceUuid = null;
                if (itemReq.getServiceId() != null && !itemReq.getServiceId().isBlank()) {
                    try {
                        serviceUuid = UUID.fromString(itemReq.getServiceId());
                    } catch (Exception ignored) {
                        serviceUuid = UUID.randomUUID();
                    }
                } else {
                    serviceUuid = UUID.randomUUID();
                }

                ServiceType sType = ServiceType.WASH_AND_FOLD;
                if (itemReq.getServiceName() != null) {
                    String sn = itemReq.getServiceName().toUpperCase();
                    if (sn.contains("DRY")) sType = ServiceType.DRY_CLEAN;
                    else if (sn.contains("IRON")) sType = ServiceType.STEAM_IRON;
                    else if (sn.contains("SHOE")) sType = ServiceType.SHOE_CLEANING;
                    else if (sn.contains("PREMIUM")) sType = ServiceType.PREMIUM_LAUNDRY;
                }

                OrderItemEntity itemEntity = OrderItemEntity.builder()
                        .order(order)
                        .serviceId(serviceUuid)
                        .categoryNameSnapshot("Apparel Care")
                        .itemNameSnapshot(itemReq.getItemName() != null ? itemReq.getItemName() : "Laundry Item")
                        .serviceTypeSnapshot(sType)
                        .unitPriceSnapshot(unitPrice)
                        .quantity(qty)
                        .subtotal(lineTotal)
                        .notes(itemReq.getIsBulk() != null && itemReq.getIsBulk() ? "Bulk Wash" : null)
                        .build();
                order.getItems().add(itemEntity);
            }
        }

        // 6. Status history
        String historyRemark = String.format("Online order received via customer portal. Assigned to nearest branch: %s (%s) [Match: %s%s]",
                nearest.getBranchName(), assignedBranchId, nearest.getMatchMethod(),
                nearest.getDistanceKm() > 0 ? ", " + nearest.getDistanceKm() + " km away" : "");

        OrderStatusHistoryEntity history = OrderStatusHistoryEntity.builder()
                .order(order)
                .previousStatus(null)
                .newStatus(OrderStatus.ORDER_CREATED)
                .remarks(historyRemark)
                .changedBy("PORTAL_ROUTER")
                .build();
        order.getStatusHistory().add(history);

        OrderEntity saved = orderRepository.save(order);

        if (req.getCouponCode() != null && !req.getCouponCode().isBlank()) {
            couponService.recordUsage(req.getCouponCode(), saved.getId(), saved.getOrderNumber(), saved.getCustomerId(), saved.getCustomerPhone(), saved.getDiscountAmount());
        }

        // 7. Auto-create initial PICKUP task in delivery_tasks table
        try {
            String taskNum = "TSK-PICK-" + (System.currentTimeMillis() % 1000000);
            jdbcTemplate.update("INSERT INTO delivery_tasks (id, task_number, order_id, order_number, task_type, status, customer_name, customer_phone, address_text, created_at, updated_at) " +
                    "VALUES (?, ?, ?, ?, 'PICKUP', 'UNASSIGNED', ?, ?, ?, NOW(), NOW())",
                    UUID.randomUUID(), taskNum, saved.getId(), saved.getOrderNumber(),
                    customerName, customerMobile, pickupText);
            log.info("Created initial pickup delivery task {} for branch {}", taskNum, assignedBranchId);
        } catch (Exception e) {
            log.warn("Could not auto-create delivery task: {}", e.getMessage());
        }

        // 8. Save outbox event for event-driven notifications
        saveOutboxEvent("ORDER", saved.getId().toString(), "OrderCreatedEvent",
                String.format("{\"orderId\":\"%s\",\"orderNumber\":\"%s\",\"branchId\":\"%s\"}",
                        saved.getId(), saved.getOrderNumber(), assignedBranchId));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", saved.getOrderNumber());
        result.put("orderId", saved.getId());
        result.put("orderNumber", saved.getOrderNumber());
        result.put("branchId", assignedBranchId);
        result.put("branchName", nearest.getBranchName());
        result.put("branchCode", nearest.getBranchCode());
        result.put("distanceKm", nearest.getDistanceKm());
        result.put("matchMethod", nearest.getMatchMethod());
        result.put("status", "ORDER_PLACED");
        result.put("totalAmount", saved.getTotalAmount());
        result.put("createdAt", saved.getCreatedAt().toString());
        return result;
    }

    private UUID syncCustomerRecord(String name, String phone, String email, String branchId, Map<String, Object> addressMap) {
        if (phone == null || phone.isBlank()) {
            return UUID.randomUUID();
        }

        try {
            List<UUID> existingIds = jdbcTemplate.query(
                    "SELECT id FROM customers WHERE phone = ?",
                    (rs, rowNum) -> (UUID) rs.getObject("id"),
                    phone
            );

            if (!existingIds.isEmpty()) {
                UUID existingId = existingIds.get(0);
                jdbcTemplate.update(
                        "UPDATE customers SET total_orders_count = COALESCE(total_orders_count, 0) + 1, updated_at = NOW() WHERE id = ?",
                        existingId
                );
                return existingId;
            }

            UUID newCustomerId = UUID.randomUUID();
            String[] nameParts = name.trim().split("\\s+", 2);
            String firstName = nameParts[0];
            String lastName = nameParts.length > 1 ? nameParts[1] : "";

            jdbcTemplate.update(
                    "INSERT INTO customers (id, branch_id, first_name, last_name, phone, email, customer_type, notes, total_orders_count, total_spent, active, created_at, updated_at, version) " +
                            "VALUES (?, ?, ?, ?, ?, ?, 'RETAIL', 'Registered via Online Ordering Portal', 1, 0, true, NOW(), NOW(), 0)",
                    newCustomerId, branchId, firstName, lastName, phone,
                    email != null && !email.isBlank() ? email : phone + "@customer.laundryshop.in"
            );

            if (addressMap != null) {
                String houseNumber = addressMap.get("houseNumber") != null ? addressMap.get("houseNumber").toString() : "";
                String street = addressMap.get("street") != null ? addressMap.get("street").toString() : "";
                String area = addressMap.get("area") != null ? addressMap.get("area").toString() : "";
                String city = addressMap.get("city") != null ? addressMap.get("city").toString() : "Bengaluru";
                String pincode = addressMap.get("pincode") != null ? addressMap.get("pincode").toString() : "";
                Double lat = addressMap.get("lat") instanceof Number ? ((Number) addressMap.get("lat")).doubleValue() : null;
                Double lng = addressMap.get("lng") instanceof Number ? ((Number) addressMap.get("lng")).doubleValue() : null;

                jdbcTemplate.update(
                        "INSERT INTO customer_addresses (id, customer_id, address_label, flat_building, street_area, city, pincode, latitude, longitude, default_address, created_at) " +
                                "VALUES (?, ?, 'Primary Delivery', ?, ?, ?, ?, ?, ?, true, NOW())",
                        UUID.randomUUID(), newCustomerId, houseNumber, street + (area.isBlank() ? "" : ", " + area),
                        city, pincode, lat, lng
                );
            }

            return newCustomerId;
        } catch (Exception e) {
            log.error("Failed to sync customer record for {}: {}", phone, e.getMessage());
            return UUID.randomUUID();
        }
    }

    private String formatAddressMap(Map<String, Object> addr, Map<String, Object> schedule) {
        if (addr == null) return "No Address Specified";
        StringBuilder sb = new StringBuilder();
        if (addr.get("houseNumber") != null) sb.append(addr.get("houseNumber")).append(", ");
        if (addr.get("street") != null) sb.append(addr.get("street")).append(", ");
        if (addr.get("area") != null) sb.append(addr.get("area")).append(", ");
        if (addr.get("city") != null) sb.append(addr.get("city")).append(" ");
        if (addr.get("pincode") != null) sb.append("- ").append(addr.get("pincode"));

        if (schedule != null) {
            sb.append(" [Schedule: ");
            if (schedule.get("date") != null) sb.append(schedule.get("date")).append(" ");
            if (schedule.get("timeSlot") != null) sb.append(schedule.get("timeSlot"));
            sb.append("]");
        }
        return sb.toString().trim();
    }
}
