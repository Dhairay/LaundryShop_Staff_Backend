package in.laundryshop.payment.repository;

import in.laundryshop.payment.entity.PaymentRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecordEntity, UUID> {
    Optional<PaymentRecordEntity> findByIdempotencyKey(String idempotencyKey);
    Optional<PaymentRecordEntity> findByGatewayPaymentLinkId(String linkId);
    List<PaymentRecordEntity> findByOrderId(UUID orderId);
}
