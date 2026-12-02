package in.laundryshop.notification.repository;

import in.laundryshop.notification.entity.NotificationLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationLogRepository extends JpaRepository<NotificationLogEntity, UUID> {
    List<NotificationLogEntity> findByOrderIdOrderByCreatedAtDesc(UUID orderId);
    List<NotificationLogEntity> findTop50ByOrderByCreatedAtDesc();
}
