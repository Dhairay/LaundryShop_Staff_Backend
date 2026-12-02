package in.laundryshop.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationLogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID orderId;

    @Column(length = 64)
    private String orderNumber;

    @Column(nullable = false, length = 20)
    private String recipientPhone;

    @Column(nullable = false, length = 100)
    private String templateId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String renderedMessage;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String provider = "META_WHATSAPP";

    @Column(length = 150)
    private String providerMessageId;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String status = "SENT"; // PENDING, SENT, DELIVERED, FAILED

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @Column(nullable = false)
    @Builder.Default
    private int retryCount = 0;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
