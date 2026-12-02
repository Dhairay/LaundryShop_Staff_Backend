package in.laundryshop.catalog.repository;

import in.laundryshop.catalog.entity.InventoryItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItemEntity, UUID> {
    Optional<InventoryItemEntity> findBySku(String sku);
    List<InventoryItemEntity> findByActive(boolean active);
    List<InventoryItemEntity> findByActiveTrue();
    List<InventoryItemEntity> findByCategory(String category);
}
