package in.laundryshop.auth.controller;

import in.laundryshop.auth.dto.AuthResponse;
import in.laundryshop.auth.dto.CreateUserRequest;
import in.laundryshop.auth.dto.LoginRequest;
import in.laundryshop.auth.dto.UpdateUserRequest;
import in.laundryshop.auth.dto.UserResponse;
import in.laundryshop.auth.service.AuthService;
import in.laundryshop.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Login successful"));
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = authService.createUser(request);
        return ResponseEntity.ok(ApiResponse.created(response, "User created successfully"));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsers(
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) String role) {
        return ResponseEntity.ok(ApiResponse.ok(authService.getUsers(branchId, role), "Users retrieved successfully"));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(authService.getUserById(id), "User retrieved successfully"));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable UUID id,
            @RequestBody UpdateUserRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String branchId) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN") && !roles.contains("ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Admins can update user details"));
        }
        return ResponseEntity.ok(ApiResponse.ok(authService.updateUser(id, request, roles, branchId), "User updated successfully"));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable UUID id,
            @RequestParam(required = false) Boolean active,
            @RequestBody(required = false) Map<String, Boolean> body,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles,
            @RequestHeader(value = "X-User-Name", defaultValue = "") String username,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String branchId) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN") && !roles.contains("ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Admins can change user status"));
        }
        boolean targetActive = active != null ? active : (body != null && body.get("active") != null ? body.get("active") : false);
        UserResponse updated = authService.updateUserStatus(id, targetActive, roles, username, branchId);
        return ResponseEntity.ok(ApiResponse.ok(updated, targetActive ? "User restored successfully" : "User soft-deleted (deactivated)"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> softDeleteUser(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles,
            @RequestHeader(value = "X-User-Name", defaultValue = "") String username,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String branchId) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN") && !roles.contains("ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Admins can soft delete users"));
        }
        UserResponse updated = authService.updateUserStatus(id, false, roles, username, branchId);
        return ResponseEntity.ok(ApiResponse.ok(updated, "User soft-deleted (deactivated)"));
    }
}
