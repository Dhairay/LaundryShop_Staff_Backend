package in.laundryshop.catalog.repository;

import in.laundryshop.catalog.entity.BranchStockEntity;
import in.laundryshop.catalog.entity.InventoryItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BranchStockRepository extends JpaRepository<BranchStockEntity, UUID> {
    List<BranchStockEntity> findByBranchId(String branchId);
    Optional<BranchStockEntity> findByBranchIdAndItem(String branchId, InventoryItemEntity item);
    Optional<BranchStockEntity> findByBranchIdAndItemId(String branchId, UUID itemId);

    @Query("SELECT s FROM BranchStockEntity s WHERE s.branchId = :branchId AND s.quantity <= s.reorderThreshold")
    List<BranchStockEntity> findLowStockForBranch(@Param("branchId") String branchId);

    @Query("SELECT s FROM BranchStockEntity s WHERE s.quantity <= s.reorderThreshold")
    List<BranchStockEntity> findAllLowStock();
}
