package in.laundryshop.order.repository;

import in.laundryshop.common.enums.OrderStatus;
import in.laundryshop.common.enums.PaymentStatus;
import in.laundryshop.order.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
    Optional<OrderEntity> findByOrderNumber(String orderNumber);
    List<OrderEntity> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    @Query("SELECT o FROM OrderEntity o WHERE " +
           "(:branchId IS NULL OR o.branchId = :branchId) AND " +
           "(:status IS NULL OR o.currentStatus = :status) AND " +
           "(:paymentStatus IS NULL OR o.paymentStatus = :paymentStatus) AND " +
           "(:query IS NULL OR :query = '' OR o.orderNumber LIKE CONCAT('%', :query, '%') OR " +
           "LOWER(o.customerName) LIKE LOWER(CONCAT('%', :query, '%')) OR o.customerPhone LIKE CONCAT('%', :query, '%')) " +
           "ORDER BY o.createdAt DESC")
    Page<OrderEntity> searchOrders(
            @Param("branchId") String branchId,
            @Param("status") OrderStatus status,
            @Param("paymentStatus") PaymentStatus paymentStatus,
            @Param("query") String query,
            Pageable pageable);

    long countByCurrentStatus(OrderStatus status);
    long countByPaymentStatus(PaymentStatus paymentStatus);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM OrderEntity o WHERE o.createdAt >= :since AND o.paymentStatus = 'PAID'")
    BigDecimal calculateRevenueSince(@Param("since") Instant since);
}
