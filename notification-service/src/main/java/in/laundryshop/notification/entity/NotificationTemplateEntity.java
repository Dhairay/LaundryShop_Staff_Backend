package in.laundryshop.notification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "notification_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationTemplateEntity {
    @Id
    @Column(length = 100)
    private String id; // ORDER_CREATED, ORDER_READY, PAYMENT_LINK, OUT_FOR_DELIVERY

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String channel = "WHATSAPP";

    @Column(nullable = false, length = 150)
    private String whatsappTemplateName;

    @Column(nullable = false, length = 10)
    @Builder.Default
    private String languageCode = "en";

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contentTemplate;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @CreationTimestamp
    private Instant createdAt;
}
