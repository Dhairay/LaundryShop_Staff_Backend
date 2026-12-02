package in.laundryshop.delivery.repository;

import in.laundryshop.common.enums.TaskStatus;
import in.laundryshop.common.enums.TaskType;
import in.laundryshop.delivery.entity.DeliveryTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeliveryTaskRepository extends JpaRepository<DeliveryTaskEntity, UUID> {
    Optional<DeliveryTaskEntity> findByTaskNumber(String taskNumber);
    List<DeliveryTaskEntity> findByDeliveryAgentIdOrderByCreatedAtDesc(UUID agentId);
    List<DeliveryTaskEntity> findByOrderId(UUID orderId);
    List<DeliveryTaskEntity> findByStatus(TaskStatus status);
    List<DeliveryTaskEntity> findByTaskTypeAndStatus(TaskType taskType, TaskStatus status);
}
