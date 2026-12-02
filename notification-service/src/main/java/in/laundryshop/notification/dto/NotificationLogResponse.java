package in.laundryshop.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLogResponse {
    private UUID id;
    private UUID orderId;
    private String orderNumber;
    private String recipientPhone;
    private String templateId;
    private String renderedMessage;
    private String provider;
    private String status;
    private Instant createdAt;
}
