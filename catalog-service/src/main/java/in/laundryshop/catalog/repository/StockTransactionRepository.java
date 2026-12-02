package in.laundryshop.catalog.repository;

import in.laundryshop.catalog.entity.StockTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StockTransactionRepository extends JpaRepository<StockTransactionEntity, UUID> {
    List<StockTransactionEntity> findAllByOrderByCreatedAtDesc();
    List<StockTransactionEntity> findByBranchIdOrderByCreatedAtDesc(String branchId);
}
