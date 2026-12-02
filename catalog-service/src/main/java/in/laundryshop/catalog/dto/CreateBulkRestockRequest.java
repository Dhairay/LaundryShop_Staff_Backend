package in.laundryshop.catalog.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBulkRestockRequest {
    private String branchId;

    @NotEmpty(message = "Items list cannot be empty")
    private List<BulkRestockItem> items;

    private String notes;

    @Builder.Default
    private String urgency = "NORMAL";

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkRestockItem {
        private UUID itemId;
        private BigDecimal quantity;
        private String notes;
    }
}
