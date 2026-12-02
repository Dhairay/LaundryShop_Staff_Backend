package in.laundryshop.common.event;

import in.laundryshop.common.enums.TaskType;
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
public class DeliveryTaskAssignedEvent {
    private UUID taskId;
    private String taskNumber;
    private UUID orderId;
    private String orderNumber;
    private TaskType taskType;
    private UUID agentId;
    private String agentName;
    private String agentPhone;
    private String customerName;
    private String customerPhone;
    private String address;
    @Builder.Default
    private Instant timestamp = Instant.now();
}
