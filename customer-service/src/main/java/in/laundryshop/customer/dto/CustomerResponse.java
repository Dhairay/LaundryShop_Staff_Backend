package in.laundryshop.customer.dto;

import in.laundryshop.common.enums.CustomerType;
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
public class CustomerResponse {
    private UUID id;
    private String branchId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String phone;
    private String email;
    private CustomerType customerType;
    private String notes;
    private int totalOrdersCount;
    private BigDecimal totalSpent;
    private boolean active;
    private List<AddressResponse> addresses;
}
