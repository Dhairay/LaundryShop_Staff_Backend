package in.laundryshop.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDeliveryAgentRequest {
    private String fullName;
    private String phone;
    private String vehicleNumber;
    private String branchId;
    private String status; // ON_DUTY, OFF_DUTY, INACTIVE
}
