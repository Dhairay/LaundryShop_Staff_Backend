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
public class StockTransactionDto {
    private UUID id;
    private String branchId;
    private UUID itemId;
    private String itemSku;
    private String itemName;
    private String itemUnit;
    private String transactionType;
    private BigDecimal quantityChange;
    private BigDecimal balanceAfter;
    private String referenceNumber;
    private String remarks;
    private String performedBy;
    private Instant createdAt;
}
