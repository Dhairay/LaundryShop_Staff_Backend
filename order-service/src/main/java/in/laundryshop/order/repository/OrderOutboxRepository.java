package in.laundryshop.order.repository;

import in.laundryshop.order.entity.OrderOutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderOutboxRepository extends JpaRepository<OrderOutboxEventEntity, UUID> {
    List<OrderOutboxEventEntity> findTop50ByStatusOrderByCreatedAtAsc(String status);
}
