package in.laundryshop.order.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OnlineOrderRequest {
    private String id;
    private String customerId;
    private String customerName;
    private String customerMobile;
    private String email;

    private Map<String, Object> pickupAddress;
    private Map<String, Object> deliveryAddress;

    private Map<String, Object> pickupSchedule;
    private Map<String, Object> deliverySchedule;

    private List<OnlineOrderItemDto> items;

    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal pickupFee;
    private BigDecimal deliveryFee;
    private BigDecimal discount;
    private String couponCode;
    private BigDecimal totalAmount;

    private String specialInstructions;
    private String internalNotes;
    private String status;
}
