package in.laundryshop.customer.repository;

import in.laundryshop.customer.entity.CustomerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<CustomerEntity, UUID> {
    Optional<CustomerEntity> findByPhoneAndBranchId(String phone, String branchId);
    Optional<CustomerEntity> findByPhone(String phone);

    @Query("SELECT c FROM CustomerEntity c WHERE " +
           "(:branchId IS NULL OR :branchId = '' OR :branchId = 'ALL' OR c.branchId = :branchId) AND " +
           "(:query IS NULL OR :query = '' OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR c.phone LIKE CONCAT('%', :query, '%'))")
    Page<CustomerEntity> searchCustomers(@Param("query") String query, @Param("branchId") String branchId, Pageable pageable);
}
