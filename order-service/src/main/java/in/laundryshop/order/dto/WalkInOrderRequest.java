package in.laundryshop.order.dto;

import in.laundryshop.common.enums.PaymentMethod;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalkInOrderRequest {
    private String customerPhone;
    private String customerName;
    private PaymentMethod paymentMethod;
    private boolean immediatePaid;
    private BigDecimal discountAmount;
    private String couponCode;
    private String internalNotes;

    @NotEmpty(message = "At least one item must be added")
    private List<OrderItemRequest> items;
}
