package in.laundryshop.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTransferStatusRequest {
    @NotBlank(message = "Status is required")
    private String status; // IN_TRANSIT, COMPLETED, CANCELLED

    private String notes;
}
