package in.laundryshop.auth.controller;

import in.laundryshop.auth.dto.AssignBranchAdminRequest;
import in.laundryshop.auth.dto.BranchResponse;
import in.laundryshop.auth.dto.CreateBranchRequest;
import in.laundryshop.auth.dto.UpdateBranchRequest;
import in.laundryshop.auth.dto.UserResponse;
import in.laundryshop.auth.service.BranchService;
import in.laundryshop.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getAllBranches() {
        return ResponseEntity.ok(ApiResponse.ok(branchService.getAllBranches(), "Branches retrieved"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BranchResponse>> getBranchById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(branchService.getBranchById(id), "Branch details retrieved"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BranchResponse>> createBranch(@Valid @RequestBody CreateBranchRequest request) {
        BranchResponse created = branchService.createBranch(request);
        return ResponseEntity.ok(ApiResponse.created(created, "Branch created successfully"));
    }

    @PutMapping("/{id}/assign-admin")
    public ResponseEntity<ApiResponse<BranchResponse>> assignAdmin(
            @PathVariable String id,
            @Valid @RequestBody AssignBranchAdminRequest request) {
        BranchResponse updated = branchService.assignAdmin(id, request);
        return ResponseEntity.ok(ApiResponse.ok(updated, "Admin assigned to branch successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BranchResponse>> updateBranch(
            @PathVariable String id,
            @RequestBody UpdateBranchRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Super Admin can update branches"));
        }
        return ResponseEntity.ok(ApiResponse.ok(branchService.updateBranch(id, request), "Branch updated successfully"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<BranchResponse>> updateBranchStatus(
            @PathVariable String id,
            @RequestParam(required = false) Boolean active,
            @RequestBody(required = false) Map<String, Boolean> body,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Super Admin can change branch status"));
        }
        boolean targetActive = active != null ? active : (body != null && body.get("active") != null ? body.get("active") : false);
        BranchResponse updated = branchService.updateBranchStatus(id, targetActive);
        return ResponseEntity.ok(ApiResponse.ok(updated, targetActive ? "Branch activated successfully" : "Branch deactivated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<BranchResponse>> deactivateBranch(
            @PathVariable String id,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Super Admin can deactivate branches"));
        }
        return ResponseEntity.ok(ApiResponse.ok(branchService.updateBranchStatus(id, false), "Branch deactivated successfully"));
    }

    @GetMapping("/nearest")
    public ResponseEntity<ApiResponse<BranchResponse>> getNearestBranch(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) String pincode) {
        BranchResponse nearest = branchService.findNearestBranch(lat, lng, pincode);
        return ResponseEntity.ok(ApiResponse.ok(nearest, "Nearest branch resolved successfully"));
    }

    @GetMapping("/available-admins")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAvailableAdmins() {
        return ResponseEntity.ok(ApiResponse.ok(branchService.getAvailableAdmins(), "Available admins retrieved"));
    }
}
