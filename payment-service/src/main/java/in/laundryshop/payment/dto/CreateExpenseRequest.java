package in.laundryshop.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateExpenseRequest {
    @NotBlank(message = "Branch ID is required")
    private String branchId;

    @NotBlank(message = "Category is required")
    private String category; // WATER, ELECTRICITY, STAFF_WAGES, ADVERTISEMENT, MAINTENANCE, RENT_FACILITY, PACKAGING_SUPPLIES, OTHER_EXTRA

    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    @NotNull(message = "Expense date is required")
    private LocalDate expenseDate;

    private String paymentMode; // CASH, UPI, BANK_TRANSFER, CARD, CREDIT_DUE
    private String vendorName;
    private String referenceNumber;
    private String notes;
}
