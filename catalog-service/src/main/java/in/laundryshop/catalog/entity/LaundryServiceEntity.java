package in.laundryshop.catalog.entity;

import in.laundryshop.common.enums.ServiceType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "services")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LaundryServiceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private ServiceCategoryEntity category;

    @Column(nullable = false, length = 150)
    private String name; // Shirt, Pant, Saree, Bedsheet, Blanket

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 100)
    private ServiceType serviceType; // WASH_AND_IRON, DRY_CLEAN, STEAM_IRON, WASH

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String pieceType = "PIECE"; // PIECE, KG

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL)
    @Builder.Default
    private List<PriceConfigurationEntity> priceConfigurations = new ArrayList<>();

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
