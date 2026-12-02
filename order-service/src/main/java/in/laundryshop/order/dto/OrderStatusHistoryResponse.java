package in.laundryshop.order.dto;

import in.laundryshop.common.enums.OrderStatus;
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
public class OrderStatusHistoryResponse {
    private UUID id;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private String remarks;
    private String changedBy;
    private Instant createdAt;
}
