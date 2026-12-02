package in.laundryshop.delivery.dto;

import in.laundryshop.common.enums.TaskStatus;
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
public class TaskHistoryResponse {
    private UUID id;
    private TaskStatus previousStatus;
    private TaskStatus newStatus;
    private String remarks;
    private String updatedBy;
    private Instant createdAt;
}
