package in.laundryshop.delivery.dto;

import in.laundryshop.common.enums.TaskStatus;
import in.laundryshop.common.enums.TaskType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryTaskResponse {
    private UUID id;
    private String taskNumber;
    private UUID orderId;
    private String orderNumber;
    private TaskType taskType;
    private UUID deliveryAgentId;
    private String deliveryAgentName;
    private String deliveryAgentPhone;
    private TaskStatus status;
    private String customerName;
    private String customerPhone;
    private String addressText;
    private Instant scheduledSlotStart;
    private Instant scheduledSlotEnd;
    private Instant actualCompletionTime;
    private Instant createdAt;
    private List<TaskHistoryResponse> history;
}
