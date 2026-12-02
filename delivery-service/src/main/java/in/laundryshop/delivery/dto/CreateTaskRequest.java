package in.laundryshop.delivery.dto;

import in.laundryshop.common.enums.TaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateTaskRequest {
    @NotNull(message = "Order ID is required")
    private UUID orderId;

    @NotBlank(message = "Order number is required")
    private String orderNumber;

    @NotNull(message = "Task type is required")
    private TaskType taskType;

    private UUID deliveryAgentId;

    @NotBlank(message = "Customer name is required")
    private String customerName;

    @NotBlank(message = "Customer phone is required")
    private String customerPhone;

    @NotBlank(message = "Address text is required")
    private String addressText;

    private Instant scheduledSlotStart;
    private Instant scheduledSlotEnd;
}
