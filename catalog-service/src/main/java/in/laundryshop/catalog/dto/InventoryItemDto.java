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
public class InventoryItemDto {
    private UUID id;
    private String sku;
    private String name;
    private String category;
    private String unit;
    private BigDecimal unitCost;
    private BigDecimal defaultMinAlertLevel;
    private String description;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
