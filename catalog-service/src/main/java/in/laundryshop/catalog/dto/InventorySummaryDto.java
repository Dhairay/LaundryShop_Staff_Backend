package in.laundryshop.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventorySummaryDto {
    private long totalItemsCount;
    private long lowStockCount;
    private BigDecimal totalStockValue;
    private long activeTransfersCount;
}
