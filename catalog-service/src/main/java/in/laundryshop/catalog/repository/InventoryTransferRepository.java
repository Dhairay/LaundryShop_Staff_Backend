package in.laundryshop.catalog.repository;

import in.laundryshop.catalog.entity.InventoryTransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryTransferRepository extends JpaRepository<InventoryTransferEntity, UUID> {
    List<InventoryTransferEntity> findAllByOrderByCreatedAtDesc();

    @Query("SELECT t FROM InventoryTransferEntity t WHERE t.sourceBranchId = :branchId OR t.targetBranchId = :branchId ORDER BY t.createdAt DESC")
    List<InventoryTransferEntity> findByBranchInvolved(@Param("branchId") String branchId);

    Optional<InventoryTransferEntity> findByTransferNumber(String transferNumber);
}
