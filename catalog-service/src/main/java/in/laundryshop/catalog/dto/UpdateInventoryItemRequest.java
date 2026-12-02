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
public class UpdateInventoryItemRequest {
    private String name;
    private String category;
    private String unit;
    private BigDecimal unitCost;
    private BigDecimal defaultMinAlertLevel;
    private String description;
    private Boolean active;
}
