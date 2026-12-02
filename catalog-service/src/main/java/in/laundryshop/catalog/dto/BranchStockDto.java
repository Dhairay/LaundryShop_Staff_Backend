package in.laundryshop.catalog.dto;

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
public class BranchStockDto {
    private UUID id;
    private String branchId;
    private UUID itemId;
    private String itemSku;
    private String itemName;
    private String itemCategory;
    private String itemUnit;
    private BigDecimal unitCost;
    private BigDecimal quantity;
    private BigDecimal reorderThreshold;
    private boolean lowStockAlert;
    private BigDecimal stockValue;
    private Instant lastRestockedAt;
    private Instant updatedAt;
}
