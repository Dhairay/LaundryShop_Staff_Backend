package in.laundryshop.order.repository;

import in.laundryshop.order.entity.CouponUsageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CouponUsageRepository extends JpaRepository<CouponUsageEntity, UUID> {
    long countByCouponId(UUID couponId);
    long countByCouponIdAndCustomerPhone(UUID couponId, String customerPhone);
    List<CouponUsageEntity> findByOrderId(UUID orderId);
    List<CouponUsageEntity> findAllByOrderByCreatedAtDesc();
}
