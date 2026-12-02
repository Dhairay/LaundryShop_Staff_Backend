package in.laundryshop.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CouponEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code; // e.g. WELCOME50, SAVE20, BULKWASH100

    @Column(nullable = false, length = 150)
    private String title; // e.g. "Welcome First Order Offer"

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 30)
    private String discountType; // PERCENTAGE, FLAT_AMOUNT

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discountValue; // 20.00 for 20% or 50.00 for ₹50

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal minOrderValue = BigDecimal.ZERO; // e.g. min ₹200 order

    @Column(precision = 10, scale = 2)
    private BigDecimal maxDiscountAmount; // max discount cap for percentage (e.g. ₹150)

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String applicableBranchId = "ALL"; // "ALL" or specific "BRANCH-001"

    @Column(nullable = false)
    @Builder.Default
    private int minCustomerOrderCount = 0; // Number of orders required by customer to unlock Super Coupon (e.g. 5, 10)

    @Column(nullable = false)
    @Builder.Default
    private boolean isSuperCoupon = false;

    private Instant validFrom;

    private Instant validUntil;

    @Builder.Default
    private int usageLimitTotal = 1000;

    @Builder.Default
    private int usageLimitPerCustomer = 1;

    @Builder.Default
    private int timesUsed = 0;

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
