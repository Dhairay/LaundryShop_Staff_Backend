package in.laundryshop.order.dto;

import in.laundryshop.common.enums.OrderStatus;
import in.laundryshop.common.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStatusRequest {
    @NotNull(message = "Target status is required")
    private OrderStatus targetStatus;
    private String remarks;
    private PaymentStatus updatePaymentStatus;
}
