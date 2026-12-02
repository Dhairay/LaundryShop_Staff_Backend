package in.laundryshop.customer.controller;

import in.laundryshop.common.dto.ApiResponse;
import in.laundryshop.common.dto.PageResponse;
import in.laundryshop.customer.dto.*;
import in.laundryshop.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createOrGetCustomer(
            @Valid @RequestBody CreateCustomerRequest request,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "BRANCH-001") String branchId) {
        CustomerResponse res = customerService.createOrGetCustomer(request, branchId);
        return ResponseEntity.ok(ApiResponse.ok(res, "Customer processed successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<CustomerResponse>>> searchCustomers(
            @RequestParam(required = false, defaultValue = "") String query,
            @RequestParam(required = false) String branchId,
            @RequestHeader(value = "X-Branch-ID", required = false) String headerBranchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String effectiveBranch = branchId != null && !branchId.isBlank() ? branchId : headerBranchId;
        PageResponse<CustomerResponse> res = customerService.searchCustomers(query, effectiveBranch, PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.ok(res, "Customers retrieved"));
    }

    @GetMapping("/by-phone")
    public ResponseEntity<ApiResponse<CustomerResponse>> getByPhone(
            @RequestParam String phone,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "BRANCH-001") String branchId) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.getByPhone(phone, branchId), "Customer found"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.getById(id), "Customer found"));
    }

    @PostMapping("/{id}/addresses")
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(
            @PathVariable UUID id,
            @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.addAddress(id, request), "Address added"));
    }
}
