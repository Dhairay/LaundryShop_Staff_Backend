package in.laundryshop.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCouponRequest {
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
    private Integer usageLimitTotal;
    private Integer usageLimitPerCustomer;
    private Integer minCustomerOrderCount;
    private Boolean isSuperCoupon;
    private Boolean active;
}
