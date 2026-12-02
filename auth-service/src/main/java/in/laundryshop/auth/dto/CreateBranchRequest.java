package in.laundryshop.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBranchRequest {
    private String id; // Optional, auto-incremented sequentially if omitted (e.g. BRANCH-003)

    @NotBlank(message = "Branch name is required")
    private String name;

    private String code; // Optional, auto-generated if omitted

    private String address;
    private String phone;
    private String email;
    private UUID adminUserId;
}
