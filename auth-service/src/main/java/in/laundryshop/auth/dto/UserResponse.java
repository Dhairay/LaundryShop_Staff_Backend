package in.laundryshop.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private UUID id;
    private String branchId;
    private String username;
    private String email;
    private String phone;
    private String fullName;
    private boolean active;
    private List<String> roles;
}
