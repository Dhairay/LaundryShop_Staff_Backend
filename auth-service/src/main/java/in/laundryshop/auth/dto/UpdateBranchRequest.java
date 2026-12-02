package in.laundryshop.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBranchRequest {
    private String name;
    private String code;
    private String address;
    private String phone;
    private String email;
    private UUID adminUserId;
    private Boolean active;
}
