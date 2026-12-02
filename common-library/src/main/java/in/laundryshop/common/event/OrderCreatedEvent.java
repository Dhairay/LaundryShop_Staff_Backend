package in.laundryshop.common.event;

import in.laundryshop.common.enums.CustomerType;
import in.laundryshop.common.enums.OrderSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {
    private UUID orderId;
    private String orderNumber;
    private String branchId;
    private UUID customerId;
    private String customerName;
    private String customerPhone;
    private CustomerType customerType;
    private OrderSource orderSource;
    private BigDecimal totalAmount;
    private boolean pickupRequired;
    private boolean dropRequired;
    private String pickupAddress;
    private String dropAddress;
    @Builder.Default
    private Instant timestamp = Instant.now();
}
