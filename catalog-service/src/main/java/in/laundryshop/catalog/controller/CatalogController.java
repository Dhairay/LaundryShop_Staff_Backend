package in.laundryshop.catalog.controller;

import in.laundryshop.catalog.dto.*;
import in.laundryshop.catalog.service.CatalogService;
import in.laundryshop.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryDto>>> getFullCatalog(
            @RequestHeader(value = "X-Branch-ID", defaultValue = "DEFAULT") String branchId) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.getFullCatalog(branchId), "Catalog retrieved"));
    }

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<List<ServiceSummaryDto>>> getAllServices(
            @RequestHeader(value = "X-Branch-ID", defaultValue = "DEFAULT") String branchId) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.getAllServices(branchId), "Services retrieved"));
    }

    @PostMapping("/services")
    public ResponseEntity<ApiResponse<ServiceSummaryDto>> createService(
            @Valid @RequestBody CreateServiceRequest request,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "DEFAULT") String branchId) {
        return ResponseEntity.ok(ApiResponse.created(catalogService.createService(request, branchId), "Service created"));
    }

    @PutMapping("/services/{id}/price")
    public ResponseEntity<ApiResponse<ServiceSummaryDto>> updatePrice(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePriceRequest request,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "DEFAULT") String branchId) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.updatePrice(id, request, branchId), "Price updated"));
    }
}
