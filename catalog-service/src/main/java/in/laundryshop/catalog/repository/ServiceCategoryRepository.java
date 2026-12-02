package in.laundryshop.catalog.repository;

import in.laundryshop.catalog.entity.ServiceCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategoryEntity, UUID> {
    List<ServiceCategoryEntity> findByActiveTrueOrderByDisplayOrderAsc();
}
