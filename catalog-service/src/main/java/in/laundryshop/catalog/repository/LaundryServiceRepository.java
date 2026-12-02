package in.laundryshop.catalog.repository;

import in.laundryshop.catalog.entity.LaundryServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface LaundryServiceRepository extends JpaRepository<LaundryServiceEntity, UUID> {
    List<LaundryServiceEntity> findByCategoryIdAndActiveTrue(UUID categoryId);
    List<LaundryServiceEntity> findByActiveTrue();

    @Query("SELECT s FROM LaundryServiceEntity s LEFT JOIN FETCH s.category WHERE s.active = true")
    List<LaundryServiceEntity> findAllWithCategory();
}
