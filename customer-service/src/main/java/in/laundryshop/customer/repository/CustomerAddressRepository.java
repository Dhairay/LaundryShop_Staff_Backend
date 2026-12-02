package in.laundryshop.customer.repository;

import in.laundryshop.customer.entity.CustomerAddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddressEntity, UUID> {
    List<CustomerAddressEntity> findByCustomerId(UUID customerId);
}
