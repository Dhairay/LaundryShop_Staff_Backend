package in.laundryshop.customer.dto;

import in.laundryshop.common.enums.CustomerType;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCustomerRequest {
    @NotBlank(message = "First name is required")
    private String firstName;
    private String lastName;

    @NotBlank(message = "Phone number is required")
    private String phone;
    private String email;
    private CustomerType customerType;
    private String notes;
    private AddressRequest defaultAddress;
}
