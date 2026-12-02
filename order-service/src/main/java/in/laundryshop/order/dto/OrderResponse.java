package in.laundryshop.order.dto;

import in.laundryshop.common.enums.CustomerType;
import in.laundryshop.common.enums.OrderSource;
import in.laundryshop.common.enums.OrderStatus;
import in.laundryshop.common.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private UUID id;
    private String orderNumber;
    private String branchId;
    private UUID customerId;
    private String customerName;
    private String customerPhone;
    private CustomerType customerType;
    private OrderSource orderSource;
    private OrderStatus currentStatus;
    private PaymentStatus paymentStatus;

    private boolean pickupRequired;
    private boolean dropRequired;
    private String pickupAddressText;
    private String dropAddressText;

    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private String couponCode;
    private BigDecimal taxAmount;
    private BigDecimal deliveryCharge;
    private BigDecimal totalAmount;

    private String internalNotes;
    private String specialInstructions;
    private String createdBy;
    private Instant createdAt;
    private Instant updatedAt;

    private List<OrderItemResponse> items;
    private List<OrderStatusHistoryResponse> statusHistory;
}
