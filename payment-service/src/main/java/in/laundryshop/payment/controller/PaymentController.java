package in.laundryshop.payment.controller;

import in.laundryshop.common.dto.ApiResponse;
import in.laundryshop.payment.dto.*;
import in.laundryshop.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/generate-link")
    public ResponseEntity<ApiResponse<PaymentRecordResponse>> generatePaymentLink(
            @Valid @RequestBody CreatePaymentLinkRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.generatePaymentLink(request), "Payment link generated"));
    }

    @PostMapping("/record-offline")
    public ResponseEntity<ApiResponse<PaymentRecordResponse>> recordOfflinePayment(
            @Valid @RequestBody RecordOfflinePaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.recordOfflinePayment(request), "Offline payment recorded"));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<List<PaymentRecordResponse>>> getPaymentsForOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.getPaymentsForOrder(orderId), "Payment records retrieved"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentRecordResponse>>> getAllPayments() {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.getAllPayments(), "Payments list retrieved"));
    }
}
