package in.laundryshop.catalog.dto;

import jakarta.validation.constraints.NotBlank;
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
public class AdjustStockRequest {
    @NotBlank(message = "Branch ID is required")
    private String branchId;

    @NotNull(message = "Item ID is required")
    private UUID itemId;

    @NotBlank(message = "Transaction type is required")
    private String transactionType; // PURCHASE_RESTOCK, USAGE_CONSUMPTION, AUDIT_ADJUSTMENT

    @NotNull(message = "Quantity change is required")
    private BigDecimal quantity;

    private BigDecimal reorderThreshold;
    private String remarks;
    private String referenceNumber;
}
