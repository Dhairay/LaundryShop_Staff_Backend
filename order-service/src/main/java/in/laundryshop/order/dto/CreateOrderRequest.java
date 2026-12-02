package in.laundryshop.order.dto;

import in.laundryshop.common.enums.CustomerType;
import in.laundryshop.common.enums.OrderSource;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    private String customerName;
    private String customerPhone;
    private CustomerType customerType;
    private OrderSource orderSource;

    private boolean pickupRequired;
    private boolean dropRequired;
    private String pickupAddress;
    private String dropAddress;

    private BigDecimal discountAmount;
    private String couponCode;
    private BigDecimal deliveryCharge;
    private String internalNotes;
    private String specialInstructions;

    @NotEmpty(message = "At least one item must be added")
    private List<OrderItemRequest> items;
}
