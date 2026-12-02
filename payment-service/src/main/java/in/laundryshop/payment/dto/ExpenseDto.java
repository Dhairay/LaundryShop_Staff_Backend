package in.laundryshop.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseDto {
    private UUID id;
    private String branchId;
    private String category;
    private String title;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String paymentMode;
    private String vendorName;
    private String referenceNumber;
    private String notes;
    private String recordedBy;
    private Instant createdAt;
    private Instant updatedAt;
}
