package in.laundryshop.catalog.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stock_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockTransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String branchId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "item_id", nullable = false)
    private InventoryItemEntity item;

    @Column(nullable = false, length = 40)
    private String transactionType; // INITIAL_STOCK, PURCHASE_RESTOCK, USAGE_CONSUMPTION, TRANSFER_OUT, TRANSFER_IN, AUDIT_ADJUSTMENT

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantityChange; // + positive for incoming/restock, - negative for usage/out

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balanceAfter;

    @Column(length = 100)
    private String referenceNumber; // e.g. TRF-2026-00101 or PO-1234

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(length = 100)
    private String performedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
