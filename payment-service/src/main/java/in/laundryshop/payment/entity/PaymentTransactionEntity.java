package in.laundryshop.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransactionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_record_id", nullable = false)
    private PaymentRecordEntity paymentRecord;

    @Column(unique = true, length = 150)
    private String gatewayTransactionId; // e.g. pay_29QQoUBcxQtee

    @Column(columnDefinition = "TEXT")
    private String rawWebhookPayload;

    @Column(nullable = false)
    @Builder.Default
    private boolean signatureVerified = false;

    @Column(nullable = false)
    private Instant eventTimestamp;

    @CreationTimestamp
    private Instant createdAt;
}
