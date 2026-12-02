package in.laundryshop.catalog.service;

import in.laundryshop.catalog.dto.*;
import in.laundryshop.catalog.entity.LaundryServiceEntity;
import in.laundryshop.catalog.entity.PriceConfigurationEntity;
import in.laundryshop.catalog.entity.ServiceCategoryEntity;
import in.laundryshop.catalog.repository.LaundryServiceRepository;
import in.laundryshop.catalog.repository.PriceConfigurationRepository;
import in.laundryshop.catalog.repository.ServiceCategoryRepository;
import in.laundryshop.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ServiceCategoryRepository categoryRepository;
    private final LaundryServiceRepository serviceRepository;
    private final PriceConfigurationRepository priceRepository;

    @Transactional(readOnly = true)
    public List<CategoryDto> getFullCatalog(String branchId) {
        String effectiveBranch = branchId != null ? branchId : "DEFAULT";
        List<ServiceCategoryEntity> categories = categoryRepository.findByActiveTrueOrderByDisplayOrderAsc();

        return categories.stream().map(cat -> {
            List<ServiceSummaryDto> services = serviceRepository.findByCategoryIdAndActiveTrue(cat.getId()).stream()
                    .map(s -> toSummaryDto(s, effectiveBranch))
                    .collect(Collectors.toList());

            return CategoryDto.builder()
                    .id(cat.getId())
                    .name(cat.getName())
                    .description(cat.getDescription())
                    .displayOrder(cat.getDisplayOrder())
                    .active(cat.isActive())
                    .services(services)
                    .build();
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ServiceSummaryDto> getAllServices(String branchId) {
        String effectiveBranch = branchId != null ? branchId : "DEFAULT";
        return serviceRepository.findAllWithCategory().stream()
                .map(s -> toSummaryDto(s, effectiveBranch))
                .collect(Collectors.toList());
    }

    @Transactional
    public ServiceSummaryDto createService(CreateServiceRequest req, String branchId) {
        String effectiveBranch = branchId != null ? branchId : "DEFAULT";
        ServiceCategoryEntity category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", req.getCategoryId()));

        LaundryServiceEntity service = LaundryServiceEntity.builder()
                .category(category)
                .name(req.getName().trim())
                .serviceType(req.getServiceType())
                .pieceType(req.getPieceType() != null ? req.getPieceType() : "PIECE")
                .description(req.getDescription())
                .active(true)
                .build();

        LaundryServiceEntity saved = serviceRepository.save(service);

        PriceConfigurationEntity price = PriceConfigurationEntity.builder()
                .branchId(effectiveBranch)
                .service(saved)
                .basePrice(req.getPrice())
                .effectiveFrom(Instant.now())
                .active(true)
                .build();

        priceRepository.save(price);

        return toSummaryDto(saved, effectiveBranch);
    }

    @Transactional
    public ServiceSummaryDto updatePrice(UUID serviceId, UpdatePriceRequest req, String branchId) {
        String effectiveBranch = branchId != null ? branchId : "DEFAULT";
        LaundryServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("LaundryService", "id", serviceId));

        // Archive previous price config
        priceRepository.findActivePrice(serviceId, effectiveBranch).ifPresent(old -> {
            old.setActive(false);
            old.setEffectiveTo(Instant.now());
            priceRepository.save(old);
        });

        PriceConfigurationEntity newPrice = PriceConfigurationEntity.builder()
                .branchId(effectiveBranch)
                .service(service)
                .basePrice(req.getNewPrice())
                .effectiveFrom(Instant.now())
                .active(true)
                .build();

        priceRepository.save(newPrice);

        return toSummaryDto(service, effectiveBranch);
    }

    private ServiceSummaryDto toSummaryDto(LaundryServiceEntity service, String branchId) {
        BigDecimal currentPrice = priceRepository.findActivePrice(service.getId(), branchId)
                .map(PriceConfigurationEntity::getBasePrice)
                .orElseGet(() -> priceRepository.findActivePrice(service.getId(), "DEFAULT")
                        .map(PriceConfigurationEntity::getBasePrice)
                        .orElse(BigDecimal.valueOf(99.00)));

        return ServiceSummaryDto.builder()
                .id(service.getId())
                .categoryId(service.getCategory().getId())
                .categoryName(service.getCategory().getName())
                .name(service.getName())
                .serviceType(service.getServiceType())
                .pieceType(service.getPieceType())
                .description(service.getDescription())
                .currentPrice(currentPrice)
                .active(service.isActive())
                .build();
    }
}
