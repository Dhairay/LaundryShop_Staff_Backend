package in.laundryshop.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAgentResponse {
    private UUID id;
    private String branchId;
    private UUID userId;
    private String fullName;
    private String phone;
    private String vehicleNumber;
    private String status;
}
