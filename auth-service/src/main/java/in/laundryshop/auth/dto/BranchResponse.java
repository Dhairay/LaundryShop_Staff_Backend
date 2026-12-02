package in.laundryshop.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchResponse {
    private String id;
    private String name;
    private String code;
    private String address;
    private String phone;
    private String email;
    private UUID adminUserId;
    private String adminFullName;
    private String adminUsername;
    private Double latitude;
    private Double longitude;
    private String servicePincodes;
    private Double maxDeliveryRadiusKm;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
