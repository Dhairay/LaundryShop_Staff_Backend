package in.laundryshop.customer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {
    private UUID id;
    private String addressLabel;
    private String flatBuilding;
    private String streetArea;
    private String landmark;
    private String city;
    private String pincode;
    private boolean defaultAddress;
    private String formattedAddress;
}
