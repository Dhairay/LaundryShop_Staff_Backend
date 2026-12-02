package in.laundryshop.payment.provider;

import in.laundryshop.payment.dto.CreatePaymentLinkRequest;

import java.math.BigDecimal;

public interface PaymentProvider {
    String getProviderName();

    PaymentLinkResult createPaymentLink(CreatePaymentLinkRequest request);

    boolean verifySignature(String rawBody, String signatureHeader);

    record PaymentLinkResult(String linkId, String linkUrl) {}
    record WebhookResult(String transactionId, String linkId, BigDecimal amount, String status, String method) {}
}
