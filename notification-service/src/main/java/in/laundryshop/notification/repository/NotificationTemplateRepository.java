package in.laundryshop.notification.repository;

import in.laundryshop.notification.entity.NotificationTemplateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplateEntity, String> {
}
