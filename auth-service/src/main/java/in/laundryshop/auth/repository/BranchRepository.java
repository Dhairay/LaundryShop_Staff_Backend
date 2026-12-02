package in.laundryshop.auth.repository;

import in.laundryshop.auth.entity.BranchEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<BranchEntity, String> {
    Optional<BranchEntity> findByCode(String code);
    boolean existsByCode(String code);
}
