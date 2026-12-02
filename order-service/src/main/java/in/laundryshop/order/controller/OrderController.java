package in.laundryshop.order.controller;

import in.laundryshop.common.dto.ApiResponse;
import in.laundryshop.common.dto.PageResponse;
import in.laundryshop.common.enums.OrderStatus;
import in.laundryshop.common.enums.PaymentStatus;
import in.laundryshop.order.dto.*;
import in.laundryshop.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "BRANCH-001") String branchId,
            @RequestHeader(value = "X-User-Name", defaultValue = "STAFF") String operator) {
        return ResponseEntity.ok(ApiResponse.created(orderService.createOrder(request, branchId, operator), "Order created"));
    }

    @PostMapping("/online")
    public ResponseEntity<Map<String, Object>> createOnlineOrder(@RequestBody OnlineOrderRequest request) {
        return ResponseEntity.ok(orderService.createOnlineOrder(request));
    }

    @PostMapping("/walk-in")
    public ResponseEntity<ApiResponse<OrderResponse>> createWalkInOrder(
            @Valid @RequestBody WalkInOrderRequest request,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "BRANCH-001") String branchId,
            @RequestHeader(value = "X-User-Name", defaultValue = "STAFF") String operator) {
        return ResponseEntity.ok(ApiResponse.created(orderService.createWalkInOrder(request, branchId, operator), "Walk-in order created"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> searchOrders(
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        PageResponse<OrderResponse> response = orderService.searchOrders(
                branchId, status, paymentStatus, query,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.ok(response, "Orders retrieved"));
    }

    @GetMapping("/metrics")
    public ResponseEntity<ApiResponse<DashboardMetricsResponse>> getMetrics(
            @RequestHeader(value = "X-Branch-ID", defaultValue = "BRANCH-001") String branchId) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getDashboardMetrics(branchId), "Dashboard metrics"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getOrderById(id), "Order found"));
    }

    @GetMapping("/by-number/{orderNumber}")
    public ResponseEntity<ApiResponse<OrderResponse>> getByOrderNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getByOrderNumber(orderNumber), "Order found"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateStatusRequest request,
            @RequestHeader(value = "X-User-Name", defaultValue = "STAFF") String operator) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.updateStatus(id, request, operator), "Order status updated"));
    }
}
