package in.laundryshop.customer.service;

import in.laundryshop.common.dto.PageResponse;
import in.laundryshop.common.enums.CustomerType;
import in.laundryshop.common.exception.ResourceNotFoundException;
import in.laundryshop.common.utils.PhoneValidator;
import in.laundryshop.customer.dto.*;
import in.laundryshop.customer.entity.CustomerAddressEntity;
import in.laundryshop.customer.entity.CustomerEntity;
import in.laundryshop.customer.repository.CustomerAddressRepository;
import in.laundryshop.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerAddressRepository addressRepository;

    @Transactional
    public CustomerResponse createOrGetCustomer(CreateCustomerRequest req, String branchId) {
        String normalizedPhone = PhoneValidator.normalize(req.getPhone());
        
        return customerRepository.findByPhoneAndBranchId(normalizedPhone, branchId)
                .map(this::toResponse)
                .orElseGet(() -> {
                    CustomerEntity customer = CustomerEntity.builder()
                            .branchId(branchId != null ? branchId : "BRANCH-001")
                            .firstName(req.getFirstName().trim())
                            .lastName(req.getLastName() != null ? req.getLastName().trim() : null)
                            .phone(normalizedPhone)
                            .email(req.getEmail())
                            .customerType(req.getCustomerType() != null ? req.getCustomerType() : CustomerType.WALK_IN_CUSTOMER)
                            .notes(req.getNotes())
                            .build();

                    if (req.getDefaultAddress() != null) {
                        AddressRequest addrReq = req.getDefaultAddress();
                        CustomerAddressEntity address = CustomerAddressEntity.builder()
                                .customer(customer)
                                .addressLabel(addrReq.getAddressLabel() != null ? addrReq.getAddressLabel() : "Home")
                                .flatBuilding(addrReq.getFlatBuilding())
                                .streetArea(addrReq.getStreetArea())
                                .landmark(addrReq.getLandmark())
                                .city(addrReq.getCity() != null ? addrReq.getCity() : "Bengaluru")
                                .pincode(addrReq.getPincode())
                                .latitude(addrReq.getLatitude())
                                .longitude(addrReq.getLongitude())
                                .defaultAddress(true)
                                .build();
                        customer.getAddresses().add(address);
                    }

                    CustomerEntity saved = customerRepository.save(customer);
                    return toResponse(saved);
                });
    }

    @Transactional(readOnly = true)
    public CustomerResponse getByPhone(String phone, String branchId) {
        String normalized = PhoneValidator.normalize(phone);
        CustomerEntity customer = customerRepository.findByPhoneAndBranchId(normalized, branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "phone", phone));
        return toResponse(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(UUID id) {
        CustomerEntity customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
        return toResponse(customer);
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> searchCustomers(String query, String branchId, Pageable pageable) {
        Page<CustomerEntity> page = customerRepository.searchCustomers(query, branchId, pageable);
        List<CustomerResponse> content = page.getContent().stream().map(this::toResponse).collect(Collectors.toList());
        return PageResponse.<CustomerResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Transactional
    public AddressResponse addAddress(UUID customerId, AddressRequest req) {
        CustomerEntity customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));

        CustomerAddressEntity address = CustomerAddressEntity.builder()
                .customer(customer)
                .addressLabel(req.getAddressLabel() != null ? req.getAddressLabel() : "Other")
                .flatBuilding(req.getFlatBuilding())
                .streetArea(req.getStreetArea())
                .landmark(req.getLandmark())
                .city(req.getCity() != null ? req.getCity() : "Bengaluru")
                .pincode(req.getPincode())
                .defaultAddress(req.isDefaultAddress())
                .build();

        CustomerAddressEntity saved = addressRepository.save(address);
        return toAddressResponse(saved);
    }

    private CustomerResponse toResponse(CustomerEntity entity) {
        List<AddressResponse> addresses = entity.getAddresses().stream()
                .map(this::toAddressResponse)
                .collect(Collectors.toList());

        return CustomerResponse.builder()
                .id(entity.getId())
                .branchId(entity.getBranchId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .fullName(entity.getFullName())
                .phone(entity.getPhone())
                .email(entity.getEmail())
                .customerType(entity.getCustomerType())
                .notes(entity.getNotes())
                .totalOrdersCount(entity.getTotalOrdersCount())
                .totalSpent(entity.getTotalSpent())
                .active(entity.isActive())
                .addresses(addresses)
                .build();
    }

    private AddressResponse toAddressResponse(CustomerAddressEntity addr) {
        return AddressResponse.builder()
                .id(addr.getId())
                .addressLabel(addr.getAddressLabel())
                .flatBuilding(addr.getFlatBuilding())
                .streetArea(addr.getStreetArea())
                .landmark(addr.getLandmark())
                .city(addr.getCity())
                .pincode(addr.getPincode())
                .defaultAddress(addr.isDefaultAddress())
                .formattedAddress(addr.toFormattedAddress())
                .build();
    }
}
