package in.laundryshop.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponValidationResponse {
    private boolean valid;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String message;
    private boolean isSuperCoupon;
    private int customerOrderCount;
    private CouponDto coupon;
}
