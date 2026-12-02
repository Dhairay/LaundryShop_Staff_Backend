package in.laundryshop.order.repository;

import in.laundryshop.order.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CouponRepository extends JpaRepository<CouponEntity, UUID> {
    Optional<CouponEntity> findByCodeIgnoreCase(String code);

    List<CouponEntity> findAllByOrderByCreatedAtDesc();

    @Query("SELECT c FROM CouponEntity c WHERE c.active = true AND " +
            "(c.applicableBranchId = 'ALL' OR c.applicableBranchId = :branchId) AND " +
            "(c.validUntil IS NULL OR c.validUntil >= :now) ORDER BY c.discountValue DESC")
    List<CouponEntity> findActiveCouponsForBranch(@Param("branchId") String branchId, @Param("now") Instant now);
}
