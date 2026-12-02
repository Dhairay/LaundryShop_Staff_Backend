package in.laundryshop.customer.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressRequest {
    private String addressLabel;
    @NotBlank(message = "Flat / Building is required")
    private String flatBuilding;
    @NotBlank(message = "Street / Area is required")
    private String streetArea;
    private String landmark;
    private String city;
    @NotBlank(message = "Pincode is required")
    private String pincode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private boolean defaultAddress;
}
