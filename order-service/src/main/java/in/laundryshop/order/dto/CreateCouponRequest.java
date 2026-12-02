package in.laundryshop.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateCouponRequest {
    @NotBlank(message = "Coupon code is required")
    private String code;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Discount type is required")
    private String discountType; // PERCENTAGE, FLAT_AMOUNT

    @NotNull(message = "Discount value is required")
    private BigDecimal discountValue;

    private BigDecimal minOrderValue;
    private BigDecimal maxDiscountAmount;
    private String applicableBranchId;
    private Instant validFrom;
    private Instant validUntil;
    private Integer usageLimitTotal;
    private Integer usageLimitPerCustomer;
    private Integer minCustomerOrderCount; // Milestone: number of orders customer must place to use
    private Boolean isSuperCoupon;
}
