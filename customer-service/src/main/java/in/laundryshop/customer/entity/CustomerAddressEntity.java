package in.laundryshop.customer.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "customer_addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerAddressEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @JsonIgnore
    private CustomerEntity customer;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String addressLabel = "Home"; // Home, Office, Other

    @Column(nullable = false, columnDefinition = "TEXT")
    private String flatBuilding;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String streetArea;

    private String landmark;

    @Column(nullable = false, length = 100)
    @Builder.Default
    private String city = "Bengaluru";

    @Column(nullable = false, length = 10)
    private String pincode;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(nullable = false)
    @Builder.Default
    private boolean defaultAddress = false;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public String toFormattedAddress() {
        StringBuilder sb = new StringBuilder();
        sb.append(flatBuilding).append(", ").append(streetArea);
        if (landmark != null && !landmark.isBlank()) {
            sb.append(" (Near ").append(landmark).append(")");
        }
        sb.append(", ").append(city).append(" - ").append(pincode);
        return sb.toString();
    }
}
