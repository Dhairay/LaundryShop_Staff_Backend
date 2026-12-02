package in.laundryshop.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "coupon_usages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CouponUsageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID couponId;

    @Column(nullable = false, length = 50)
    private String couponCode;

    @Column(nullable = false)
    private UUID orderId;

    @Column(nullable = false, length = 64)
    private String orderNumber;

    private UUID customerId;

    @Column(length = 20)
    private String customerPhone;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discountApplied;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
