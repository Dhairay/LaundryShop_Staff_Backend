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
public class InventoryTransferDto {
    private UUID id;
    private String transferNumber;
    private String sourceBranchId;
    private String targetBranchId;
    private UUID itemId;
    private String itemSku;
    private String itemName;
    private String itemCategory;
    private String itemUnit;
    private BigDecimal quantity;
    private String status;
    private String notes;
    private String initiatedBy;
    private String completedBy;
    private Instant createdAt;
    private Instant completedAt;
}
