package in.laundryshop.catalog.repository;

import in.laundryshop.catalog.entity.PriceConfigurationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PriceConfigurationRepository extends JpaRepository<PriceConfigurationEntity, UUID> {
    @Query("SELECT p FROM PriceConfigurationEntity p WHERE p.service.id = :serviceId " +
           "AND (p.branchId = :branchId OR p.branchId = 'DEFAULT') AND p.active = true " +
           "ORDER BY (CASE WHEN p.branchId = :branchId THEN 1 ELSE 2 END), p.effectiveFrom DESC LIMIT 1")
    Optional<PriceConfigurationEntity> findActivePrice(@Param("serviceId") UUID serviceId, @Param("branchId") String branchId);
}
