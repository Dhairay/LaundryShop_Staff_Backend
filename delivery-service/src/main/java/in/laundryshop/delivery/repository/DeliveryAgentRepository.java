package in.laundryshop.delivery.repository;

import in.laundryshop.delivery.entity.DeliveryAgentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeliveryAgentRepository extends JpaRepository<DeliveryAgentEntity, UUID> {
    Optional<DeliveryAgentEntity> findByUserId(UUID userId);
    Optional<DeliveryAgentEntity> findByPhone(String phone);
    List<DeliveryAgentEntity> findByStatusIn(List<String> statuses);
    List<DeliveryAgentEntity> findByBranchId(String branchId);
}
