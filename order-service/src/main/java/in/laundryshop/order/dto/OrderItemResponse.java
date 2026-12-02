package in.laundryshop.order.dto;

import in.laundryshop.common.enums.ServiceType;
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
public class OrderItemResponse {
    private UUID id;
    private UUID serviceId;
    private String categoryName;
    private String itemName;
    private ServiceType serviceType;
    private BigDecimal unitPrice;
    private int quantity;
    private BigDecimal subtotal;
    private String notes;
}
