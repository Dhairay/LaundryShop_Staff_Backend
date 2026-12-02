package in.laundryshop.payment.provider;

import in.laundryshop.payment.dto.CreatePaymentLinkRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@Component
@Slf4j
public class RazorpayPaymentProviderImpl implements PaymentProvider {

    @Value("${payment.gateway.razorpay.webhook-secret:webhookSecretSignature321}")
    private String webhookSecret;

    @Override
    public String getProviderName() {
        return "RAZORPAY";
    }

    @Override
    public PaymentLinkResult createPaymentLink(CreatePaymentLinkRequest request) {
        // In real production environment: Calls Razorpay Client API: /v1/payment_links
        // Generates compliant payment short URL
        String linkId = "plink_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
        String url = "https://rzp.io/i/" + linkId.substring(6);

        log.info("Generated Razorpay payment link for Order {}: {}", request.getOrderNumber(), url);
        return new PaymentLinkResult(linkId, url);
    }

    @Override
    public boolean verifySignature(String rawBody, String signatureHeader) {
        if (signatureHeader == null || rawBody == null) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);
            byte[] hash = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return MessageDigest.isEqual(hexString.toString().getBytes(), signatureHeader.getBytes());
        } catch (Exception e) {
            log.error("Error verifying Razorpay HMAC SHA256 signature: {}", e.getMessage());
            return false;
        }
    }
}
