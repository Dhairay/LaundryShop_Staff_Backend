package in.laundryshop.payment.controller;

import in.laundryshop.common.dto.ApiResponse;
import in.laundryshop.payment.dto.*;
import in.laundryshop.payment.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpenseDto>>> getExpenses(
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String headerBranchId) {
        String targetBranch = (branchId != null && !branchId.isBlank() && !"ALL".equalsIgnoreCase(branchId)) ? branchId
                : (headerBranchId != null && !headerBranchId.isBlank() && !"ALL".equalsIgnoreCase(headerBranchId) ? headerBranchId : null);
        String targetCategory = (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category)) ? category : null;
        return ResponseEntity.ok(ApiResponse.ok(expenseService.getExpenses(targetBranch, targetCategory, startDate, endDate), "Expenses retrieved"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseDto>> createExpense(
            @Valid @RequestBody CreateExpenseRequest request,
            @RequestHeader(value = "X-User-Name", defaultValue = "ADMIN") String operator) {
        return ResponseEntity.ok(ApiResponse.created(expenseService.createExpense(request, operator), "Expense recorded successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseDto>> updateExpense(
            @PathVariable UUID id,
            @Valid @RequestBody CreateExpenseRequest request,
            @RequestHeader(value = "X-User-Name", defaultValue = "ADMIN") String operator) {
        return ResponseEntity.ok(ApiResponse.ok(expenseService.updateExpense(id, request, operator), "Expense updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(@PathVariable UUID id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Expense deleted successfully"));
    }

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<ExpenseAnalyticsDto>> getAnalytics(
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String headerBranchId) {
        String targetBranch = (branchId != null && !branchId.isBlank() && !"ALL".equalsIgnoreCase(branchId)) ? branchId
                : (headerBranchId != null && !headerBranchId.isBlank() && !"ALL".equalsIgnoreCase(headerBranchId) ? headerBranchId : null);
        return ResponseEntity.ok(ApiResponse.ok(expenseService.getAnalytics(targetBranch, startDate, endDate), "Expense analytics retrieved"));
    }
}
