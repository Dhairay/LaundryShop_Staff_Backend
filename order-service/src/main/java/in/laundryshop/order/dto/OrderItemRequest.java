package in.laundryshop.order.dto;

import in.laundryshop.common.enums.ServiceType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequest {
    @NotNull(message = "Service ID is required")
    private UUID serviceId;

    @NotNull(message = "Category name snapshot is required")
    private String categoryName;

    @NotNull(message = "Item name snapshot is required")
    private String itemName;

    @NotNull(message = "Service type snapshot is required")
    private ServiceType serviceType;

    @NotNull(message = "Unit price snapshot is required")
    @Positive(message = "Unit price must be positive")
    private BigDecimal unitPrice;

    @Positive(message = "Quantity must be greater than zero")
    private int quantity;

    private String notes;
}
