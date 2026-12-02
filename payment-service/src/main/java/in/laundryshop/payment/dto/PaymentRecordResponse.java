package in.laundryshop.payment.dto;

import in.laundryshop.common.enums.PaymentMethod;
import in.laundryshop.common.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRecordResponse {
    private UUID id;
    private UUID orderId;
    private String orderNumber;
    private BigDecimal amount;
    private String currency;
    private String provider;
    private String gatewayPaymentLinkId;
    private String gatewayPaymentLinkUrl;
    private PaymentStatus status;
    private PaymentMethod paymentMethod;
    private Instant createdAt;
}
