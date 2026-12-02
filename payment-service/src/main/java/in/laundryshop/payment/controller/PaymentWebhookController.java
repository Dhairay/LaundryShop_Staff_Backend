package in.laundryshop.payment.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.laundryshop.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments/webhook")
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookController {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    @PostMapping("/razorpay")
    public ResponseEntity<String> handleRazorpayWebhook(
            @RequestBody String rawPayload,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature) {
        log.info("Received Razorpay Webhook Event");
        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            String event = root.path("event").asText();

            if ("payment_link.paid".equalsIgnoreCase(event) || "payment.captured".equalsIgnoreCase(event)) {
                String linkId = root.path("payload").path("payment_link").path("entity").path("id").asText();
                String paymentId = root.path("payload").path("payment").path("entity").path("id").asText();
                if (paymentId.isBlank()) {
                    paymentId = "txn_" + System.currentTimeMillis();
                }

                paymentService.processWebhook(rawPayload, signature, linkId, paymentId);
            }
            return ResponseEntity.ok("{\"status\":\"ok\"}");
        } catch (Exception e) {
            log.error("Failed handling Razorpay webhook: {}", e.getMessage());
            return ResponseEntity.badRequest().body("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
