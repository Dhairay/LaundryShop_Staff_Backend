package in.laundryshop.order.controller;

import in.laundryshop.common.dto.ApiResponse;
import in.laundryshop.order.dto.*;
import in.laundryshop.order.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CouponDto>>> getAllCoupons() {
        return ResponseEntity.ok(ApiResponse.ok(couponService.getAllCoupons(), "Coupons retrieved"));
    }

    @GetMapping("/applicable")
    public ResponseEntity<ApiResponse<List<CouponDto>>> getApplicableCoupons(
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) BigDecimal orderAmount) {
        return ResponseEntity.ok(ApiResponse.ok(couponService.getApplicableCoupons(branchId, orderAmount), "Applicable coupons retrieved"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CouponDto>> createCoupon(
            @Valid @RequestBody CreateCouponRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Coupons can only be created and managed by Super Admin"));
        }
        return ResponseEntity.ok(ApiResponse.created(couponService.createCoupon(request), "Coupon created successfully"));
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<CouponValidationResponse>> validateCoupon(@Valid @RequestBody ValidateCouponRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(couponService.validateCoupon(request), "Coupon validation complete"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CouponDto>> updateCoupon(
            @PathVariable UUID id,
            @RequestBody UpdateCouponRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Coupons can only be edited by Super Admin"));
        }
        return ResponseEntity.ok(ApiResponse.ok(couponService.updateCoupon(id, request), "Coupon updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCoupon(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Coupons can only be deleted by Super Admin"));
        }
        couponService.deleteCoupon(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Coupon deleted successfully"));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<CouponDto>> toggleActive(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Coupons can only be managed by Super Admin"));
        }
        return ResponseEntity.ok(ApiResponse.ok(couponService.toggleActive(id), "Coupon status updated"));
    }
}
