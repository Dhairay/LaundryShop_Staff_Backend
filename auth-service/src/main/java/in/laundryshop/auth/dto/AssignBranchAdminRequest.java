package in.laundryshop.auth.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignBranchAdminRequest {
    @NotNull(message = "Admin user ID is required")
    private UUID adminUserId;
}
