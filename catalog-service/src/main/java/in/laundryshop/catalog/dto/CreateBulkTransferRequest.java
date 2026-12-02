package in.laundryshop.catalog.dto;

import jakarta.validation.constraints.NotBlank;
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
public class CreateBulkTransferRequest {
    @NotBlank(message = "Source branch is required")
    private String sourceBranchId;

    @NotBlank(message = "Target branch is required")
    private String targetBranchId;

    @NotEmpty(message = "Items list cannot be empty")
    private List<BulkTransferItem> items;

    private String notes;

    @Builder.Default
    private boolean autoFulfill = false;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkTransferItem {
        private UUID itemId;
        private BigDecimal quantity;
        private String notes;
    }
}
