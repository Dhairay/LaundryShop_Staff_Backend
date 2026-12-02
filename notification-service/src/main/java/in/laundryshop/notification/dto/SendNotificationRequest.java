package in.laundryshop.notification.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendNotificationRequest {
    private UUID orderId;
    private String orderNumber;

    @NotBlank(message = "Recipient phone is required")
    private String recipientPhone;

    @NotBlank(message = "Template ID is required")
    private String templateId; // ORDER_CREATED, ORDER_READY, PAYMENT_LINK, OUT_FOR_DELIVERY

    private Map<String, String> parameters;
}
