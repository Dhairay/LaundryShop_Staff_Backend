package in.laundryshop.catalog.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateRestockRequisitionRequest {
    private String branchId;

    @NotNull(message = "Item ID is required")
    private UUID itemId;

    @NotNull(message = "Quantity is required")
    private BigDecimal quantity;

    private String notes;

    @Builder.Default
    private String urgency = "NORMAL"; // NORMAL, HIGH, CRITICAL
}
