package in.laundryshop.order.service;

import in.laundryshop.common.exception.BusinessException;
import in.laundryshop.common.exception.ResourceNotFoundException;
import in.laundryshop.order.dto.*;
import in.laundryshop.order.entity.CouponEntity;
import in.laundryshop.order.entity.CouponUsageEntity;
import in.laundryshop.order.repository.CouponRepository;
import in.laundryshop.order.repository.CouponUsageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<CouponDto> getAllCoupons() {
        return couponRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<CouponDto> getApplicableCoupons(String branchId, BigDecimal orderAmount) {
        String targetBranch = (branchId != null && !branchId.isBlank()) ? branchId : "ALL";
        List<CouponEntity> activeList = couponRepository.findActiveCouponsForBranch(targetBranch, Instant.now());

        return activeList.stream()
                .filter(c -> orderAmount == null || c.getMinOrderValue() == null || orderAmount.compareTo(c.getMinOrderValue()) >= 0)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public CouponDto createCoupon(CreateCouponRequest request) {
        String code = request.getCode().toUpperCase().trim();
        if (couponRepository.findByCodeIgnoreCase(code).isPresent()) {
            throw new IllegalArgumentException("Coupon code already exists: " + code);
        }

        int minOrders = request.getMinCustomerOrderCount() != null ? request.getMinCustomerOrderCount() : 0;
        boolean isSuper = minOrders > 0 || Boolean.TRUE.equals(request.getIsSuperCoupon());

        CouponEntity entity = CouponEntity.builder()
                .code(code)
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .discountType(request.getDiscountType().toUpperCase().trim())
                .discountValue(request.getDiscountValue())
                .minOrderValue(request.getMinOrderValue() != null ? request.getMinOrderValue() : BigDecimal.ZERO)
                .maxDiscountAmount(request.getMaxDiscountAmount())
                .applicableBranchId(request.getApplicableBranchId() != null && !request.getApplicableBranchId().isBlank() ? request.getApplicableBranchId() : "ALL")
                .minCustomerOrderCount(minOrders)
                .isSuperCoupon(isSuper)
                .validFrom(request.getValidFrom() != null ? request.getValidFrom() : Instant.now())
                .validUntil(request.getValidUntil())
                .usageLimitTotal(request.getUsageLimitTotal() != null ? request.getUsageLimitTotal() : 1000)
                .usageLimitPerCustomer(request.getUsageLimitPerCustomer() != null ? request.getUsageLimitPerCustomer() : 1)
                .active(true)
                .timesUsed(0)
                .build();

        CouponEntity saved = couponRepository.save(entity);
        return mapToDto(saved);
    }

    @Transactional
    public CouponDto toggleActive(UUID id) {
        CouponEntity entity = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));
        entity.setActive(!entity.isActive());
        return mapToDto(couponRepository.save(entity));
    }

    @Transactional
    public CouponDto updateCoupon(UUID id, UpdateCouponRequest request) {
        CouponEntity entity = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));

        if (request.getCode() != null && !request.getCode().isBlank()) {
            String normalizedCode = request.getCode().toUpperCase().trim();
            couponRepository.findByCodeIgnoreCase(normalizedCode).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new BusinessException("Coupon code already exists: " + normalizedCode, HttpStatus.CONFLICT, "COUPON_CODE_EXISTS");
                }
            });
            entity.setCode(normalizedCode);
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            entity.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription().isBlank() ? null : request.getDescription().trim());
        }
        if (request.getDiscountType() != null && !request.getDiscountType().isBlank()) {
            entity.setDiscountType(request.getDiscountType().toUpperCase().trim());
        }
        if (request.getDiscountValue() != null) {
            entity.setDiscountValue(request.getDiscountValue());
        }
        if (request.getMinOrderValue() != null) {
            entity.setMinOrderValue(request.getMinOrderValue());
        }
        if ("FLAT_AMOUNT".equalsIgnoreCase(entity.getDiscountType())) {
            entity.setMaxDiscountAmount(null);
        } else if (request.getMaxDiscountAmount() != null) {
            entity.setMaxDiscountAmount(request.getMaxDiscountAmount());
        }
        if (request.getApplicableBranchId() != null && !request.getApplicableBranchId().isBlank()) {
            entity.setApplicableBranchId(request.getApplicableBranchId().trim());
        }
        if (request.getValidFrom() != null) {
            entity.setValidFrom(request.getValidFrom());
        }
        if (request.getValidUntil() != null) {
            entity.setValidUntil(request.getValidUntil());
        }
        if (request.getUsageLimitTotal() != null) {
            entity.setUsageLimitTotal(request.getUsageLimitTotal());
        }
        if (request.getUsageLimitPerCustomer() != null) {
            entity.setUsageLimitPerCustomer(request.getUsageLimitPerCustomer());
        }
        if (request.getIsSuperCoupon() != null || request.getMinCustomerOrderCount() != null) {
            boolean isSuper = Boolean.TRUE.equals(request.getIsSuperCoupon());
            int minOrders = request.getMinCustomerOrderCount() != null ? request.getMinCustomerOrderCount() : entity.getMinCustomerOrderCount();
            if (!isSuper && request.getIsSuperCoupon() != null) {
                minOrders = 0;
            }
            entity.setMinCustomerOrderCount(minOrders);
            entity.setSuperCoupon(isSuper || minOrders > 0);
        }
        if (request.getActive() != null) {
            entity.setActive(request.getActive());
        }

        CouponEntity saved = couponRepository.save(entity);
        return mapToDto(saved);
    }

    @Transactional
    public void deleteCoupon(UUID id) {
        CouponEntity entity = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));
        couponRepository.delete(entity);
    }

    public CouponValidationResponse validateCoupon(ValidateCouponRequest request) {
        String code = request.getCode().toUpperCase().trim();
        Optional<CouponEntity> opt = couponRepository.findByCodeIgnoreCase(code);

        if (opt.isEmpty()) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .discountAmount(BigDecimal.ZERO)
                    .finalAmount(request.getOrderAmount())
                    .message("Invalid coupon code '" + code + "'")
                    .build();
        }

        CouponEntity coupon = opt.get();

        if (!coupon.isActive()) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .discountAmount(BigDecimal.ZERO)
                    .finalAmount(request.getOrderAmount())
                    .message("Coupon is inactive or expired")
                    .build();
        }

        Instant now = Instant.now();
        if (coupon.getValidUntil() != null && now.isAfter(coupon.getValidUntil())) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .discountAmount(BigDecimal.ZERO)
                    .finalAmount(request.getOrderAmount())
                    .message("Coupon expired on " + coupon.getValidUntil())
                    .build();
        }

        if (coupon.getValidFrom() != null && now.isBefore(coupon.getValidFrom())) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .discountAmount(BigDecimal.ZERO)
                    .finalAmount(request.getOrderAmount())
                    .message("Coupon is not active yet")
                    .build();
        }

        if (!"ALL".equalsIgnoreCase(coupon.getApplicableBranchId()) &&
                request.getBranchId() != null &&
                !coupon.getApplicableBranchId().equalsIgnoreCase(request.getBranchId())) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .discountAmount(BigDecimal.ZERO)
                    .finalAmount(request.getOrderAmount())
                    .message("Coupon is only applicable at branch: " + coupon.getApplicableBranchId())
                    .build();
        }

        if (request.getOrderAmount() != null && coupon.getMinOrderValue() != null &&
                request.getOrderAmount().compareTo(coupon.getMinOrderValue()) < 0) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .discountAmount(BigDecimal.ZERO)
                    .finalAmount(request.getOrderAmount())
                    .message("Minimum order amount of ₹" + coupon.getMinOrderValue() + " required to use this coupon")
                    .build();
        }

        if (coupon.getTimesUsed() >= coupon.getUsageLimitTotal()) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .discountAmount(BigDecimal.ZERO)
                    .finalAmount(request.getOrderAmount())
                    .message("Coupon overall usage limit reached")
                    .build();
        }

        // Query customer historical completed/active orders count
        int customerOrderCount = 0;
        if (request.getCustomerPhone() != null && !request.getCustomerPhone().isBlank()) {
            try {
                Integer cnt = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM orders WHERE customer_phone = ? AND current_status != 'CANCELLED'",
                        Integer.class,
                        request.getCustomerPhone().trim()
                );
                if (cnt != null) customerOrderCount = cnt;
            } catch (Exception ex) {
                log.warn("Could not query customer order count: {}", ex.getMessage());
            }
        }

        // Tiered Milestone check for Super Coupons
        if (coupon.getMinCustomerOrderCount() > 0) {
            if (customerOrderCount < coupon.getMinCustomerOrderCount()) {
                return CouponValidationResponse.builder()
                        .valid(false)
                        .isSuperCoupon(true)
                        .customerOrderCount(customerOrderCount)
                        .discountAmount(BigDecimal.ZERO)
                        .finalAmount(request.getOrderAmount())
                        .message("🌟 Super Coupon Milestone: Requires at least " + coupon.getMinCustomerOrderCount() +
                                " completed orders! Customer currently has " + customerOrderCount + " order(s). Keep ordering to unlock!")
                        .coupon(mapToDto(coupon))
                        .build();
            }
        }

        if (request.getCustomerPhone() != null && !request.getCustomerPhone().isBlank()) {
            long usedByCustomer = couponUsageRepository.countByCouponIdAndCustomerPhone(coupon.getId(), request.getCustomerPhone().trim());
            if (usedByCustomer >= coupon.getUsageLimitPerCustomer()) {
                return CouponValidationResponse.builder()
                        .valid(false)
                        .discountAmount(BigDecimal.ZERO)
                        .finalAmount(request.getOrderAmount())
                        .message("You have already used this coupon maximum allowed times (" + coupon.getUsageLimitPerCustomer() + ")")
                        .build();
            }
        }

        // Calculate discount
        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal orderAmount = request.getOrderAmount() != null ? request.getOrderAmount() : BigDecimal.ZERO;

        if ("PERCENTAGE".equalsIgnoreCase(coupon.getDiscountType())) {
            discount = orderAmount.multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                discount = coupon.getMaxDiscountAmount();
            }
        } else { // FLAT_AMOUNT
            discount = coupon.getDiscountValue();
            if (discount.compareTo(orderAmount) > 0) {
                discount = orderAmount;
            }
        }

        BigDecimal finalAmount = orderAmount.subtract(discount);
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            finalAmount = BigDecimal.ZERO;
        }

        boolean isSuper = coupon.isSuperCoupon() || coupon.getMinCustomerOrderCount() > 0;
        String successMsg = isSuper
                ? "🎉 Super Coupon applied! (" + coupon.getMinCustomerOrderCount() + "+ orders milestone unlocked: " + coupon.getCode() + ") Saved ₹" + discount
                : "Coupon '" + coupon.getCode() + "' applied successfully! You saved ₹" + discount;

        return CouponValidationResponse.builder()
                .valid(true)
                .isSuperCoupon(isSuper)
                .customerOrderCount(customerOrderCount)
                .discountAmount(discount)
                .finalAmount(finalAmount)
                .message(successMsg)
                .coupon(mapToDto(coupon))
                .build();
    }

    @Transactional
    public void recordUsage(String code, UUID orderId, String orderNumber, UUID customerId, String customerPhone, BigDecimal discountApplied) {
        if (code == null || code.isBlank()) return;

        couponRepository.findByCodeIgnoreCase(code.trim()).ifPresent(coupon -> {
            coupon.setTimesUsed(coupon.getTimesUsed() + 1);
            couponRepository.save(coupon);

            CouponUsageEntity usage = CouponUsageEntity.builder()
                    .couponId(coupon.getId())
                    .couponCode(coupon.getCode())
                    .orderId(orderId)
                    .orderNumber(orderNumber)
                    .customerId(customerId)
                    .customerPhone(customerPhone)
                    .discountApplied(discountApplied != null ? discountApplied : BigDecimal.ZERO)
                    .build();
            couponUsageRepository.save(usage);
        });
    }

    // Default coupons seeding removed: Coupons are created dynamically by Super Admin

    private CouponDto mapToDto(CouponEntity c) {
        return CouponDto.builder()
                .id(c.getId())
                .code(c.getCode())
                .title(c.getTitle())
                .description(c.getDescription())
                .discountType(c.getDiscountType())
                .discountValue(c.getDiscountValue())
                .minOrderValue(c.getMinOrderValue())
                .maxDiscountAmount(c.getMaxDiscountAmount())
                .applicableBranchId(c.getApplicableBranchId())
                .minCustomerOrderCount(c.getMinCustomerOrderCount())
                .isSuperCoupon(c.isSuperCoupon() || c.getMinCustomerOrderCount() > 0)
                .validFrom(c.getValidFrom())
                .validUntil(c.getValidUntil())
                .usageLimitTotal(c.getUsageLimitTotal())
                .usageLimitPerCustomer(c.getUsageLimitPerCustomer())
                .timesUsed(c.getTimesUsed())
                .active(c.isActive())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
