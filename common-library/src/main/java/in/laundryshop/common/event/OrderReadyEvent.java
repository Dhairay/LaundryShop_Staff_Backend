package in.laundryshop.common.event;

import in.laundryshop.common.enums.CustomerType;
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
public class OrderReadyEvent {
    private UUID orderId;
    private String orderNumber;
    private String branchId;
    private UUID customerId;
    private String customerName;
    private String customerPhone;
    private CustomerType customerType;
    private BigDecimal amountPayable;
    private boolean dropRequired;
    private String dropAddress;
    @Builder.Default
    private Instant timestamp = Instant.now();
}
