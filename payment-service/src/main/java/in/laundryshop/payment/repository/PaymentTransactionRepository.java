package in.laundryshop.payment.repository;

import in.laundryshop.payment.entity.PaymentTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransactionEntity, UUID> {
    Optional<PaymentTransactionEntity> findByGatewayTransactionId(String gatewayTransactionId);
}
