package in.laundryshop.order.dto;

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
public class CouponDto {
    private UUID id;
    private String code;
    private String title;
    private String description;
    private String discountType; // PERCENTAGE, FLAT_AMOUNT
    private BigDecimal discountValue;
    private BigDecimal minOrderValue;
    private BigDecimal maxDiscountAmount;
    private String applicableBranchId;
    private Instant validFrom;
    private Instant validUntil;
    private int usageLimitTotal;
    private int usageLimitPerCustomer;
    private int timesUsed;
    private int minCustomerOrderCount;
    private boolean isSuperCoupon;
    private boolean active;
    private Instant createdAt;
}
