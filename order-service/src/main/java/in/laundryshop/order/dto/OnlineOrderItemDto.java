package in.laundryshop.order.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OnlineOrderItemDto {
    private String serviceId;
    private String serviceName;
    private String itemId;
    private String itemName;
    private Integer quantity;
    private BigDecimal price;
    private Boolean isBulk;
}
