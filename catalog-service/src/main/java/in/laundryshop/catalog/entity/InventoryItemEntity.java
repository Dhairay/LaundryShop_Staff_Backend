package in.laundryshop.catalog.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String sku; // e.g. INV-DET-001

    @Column(nullable = false, length = 150)
    private String name; // e.g. "Eco Pro Detergent Liquid 5L"

    @Column(nullable = false, length = 50)
    private String category; // DETERGENT, FABRIC_CARE, PACKAGING, CHEMICAL, EQUIPMENT_SUPPLIES, OTHER

    @Column(nullable = false, length = 30)
    private String unit; // LITERS, KG, PIECES, BOXES, ROLLS, PACKS

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal unitCost = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal defaultMinAlertLevel = BigDecimal.valueOf(10);

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
