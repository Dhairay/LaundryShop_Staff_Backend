package in.laundryshop.catalog.controller;

import in.laundryshop.catalog.dto.*;
import in.laundryshop.catalog.service.InventoryService;
import in.laundryshop.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/items")
    public ResponseEntity<ApiResponse<List<InventoryItemDto>>> getAllItems(
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getAllItems(active), "Inventory items retrieved"));
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<InventoryItemDto>> createItem(
            @Valid @RequestBody CreateInventoryItemRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Super Admin can create master catalog items"));
        }
        return ResponseEntity.ok(ApiResponse.created(inventoryService.createItem(request), "Inventory item created"));
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<ApiResponse<InventoryItemDto>> updateItem(
            @PathVariable UUID id,
            @RequestBody UpdateInventoryItemRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Super Admin can edit master catalog items"));
        }
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.updateItem(id, request), "Inventory item updated successfully"));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<ApiResponse<InventoryItemDto>> softDeleteItem(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Super Admin can soft delete master catalog items"));
        }
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.softDeleteItem(id), "Inventory item deactivated (soft deleted)"));
    }

    @PatchMapping("/items/{id}/status")
    public ResponseEntity<ApiResponse<InventoryItemDto>> toggleItemStatus(
            @PathVariable UUID id,
            @RequestParam boolean active,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Super Admin can update master catalog item status"));
        }
        UpdateInventoryItemRequest req = UpdateInventoryItemRequest.builder().active(active).build();
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.updateItem(id, req), "Inventory item status updated"));
    }

    @GetMapping({"/stock", "/stocks"})
    public ResponseEntity<ApiResponse<List<BranchStockDto>>> getStock(
            @RequestParam(required = false) String branchId,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String headerBranchId) {
        String targetBranch = (branchId != null && !branchId.isBlank() && !"ALL".equalsIgnoreCase(branchId)) ? branchId
                : (headerBranchId != null && !headerBranchId.isBlank() && !"ALL".equalsIgnoreCase(headerBranchId) ? headerBranchId : null);
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getStock(targetBranch), "Branch stock retrieved"));
    }

    @PostMapping({"/stock/adjust", "/stocks/adjust"})
    public ResponseEntity<ApiResponse<BranchStockDto>> adjustStock(
            @Valid @RequestBody AdjustStockRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles,
            @RequestHeader(value = "X-User-Name", defaultValue = "STAFF") String operator) {
        // Only Super Admin can perform AUDIT_ADJUSTMENT or arbitrary manual balance edits.
        // Branch operators can log daily USAGE_CONSUMPTION.
        if ("AUDIT_ADJUSTMENT".equalsIgnoreCase(request.getTransactionType()) && !roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Branch Admins cannot arbitrarily modify inventory. Please request restock from Central Warehouse."));
        }
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.adjustStock(request, operator), "Stock updated successfully"));
    }

    @GetMapping("/transfers")
    public ResponseEntity<ApiResponse<List<InventoryTransferDto>>> getTransfers(
            @RequestParam(required = false) String branchId,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String headerBranchId) {
        String targetBranch = (branchId != null && !branchId.isBlank() && !"ALL".equalsIgnoreCase(branchId)) ? branchId
                : (headerBranchId != null && !headerBranchId.isBlank() && !"ALL".equalsIgnoreCase(headerBranchId) ? headerBranchId : null);
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getTransfers(targetBranch), "Inventory transfers retrieved"));
    }

    @PostMapping("/transfers")
    public ResponseEntity<ApiResponse<InventoryTransferDto>> createTransfer(
            @Valid @RequestBody CreateTransferRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles,
            @RequestHeader(value = "X-User-Name", defaultValue = "ADMIN") String operator) {
        // Branch Admin cannot move inventory
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Branch Admins cannot move inventory. Only Super Admin can initiate transfers. Please request restock from Central Warehouse."));
        }
        return ResponseEntity.ok(ApiResponse.created(inventoryService.createTransfer(request, operator), "Transfer initiated"));
    }

    @PostMapping("/transfers/bulk")
    public ResponseEntity<ApiResponse<List<InventoryTransferDto>>> createBulkTransfer(
            @Valid @RequestBody CreateBulkTransferRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles,
            @RequestHeader(value = "X-User-Name", defaultValue = "ADMIN") String operator) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Super Admin can initiate bulk inventory transfers from warehouse"));
        }
        return ResponseEntity.ok(ApiResponse.created(inventoryService.createBulkTransfer(request, operator), "Bulk inventory shipment dispatched"));
    }

    @PostMapping("/restock-requests")
    public ResponseEntity<ApiResponse<InventoryTransferDto>> createRestockRequest(
            @Valid @RequestBody CreateRestockRequisitionRequest request,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String headerBranchId,
            @RequestHeader(value = "X-User-Name", defaultValue = "ADMIN") String operator) {
        String targetBranch = (request.getBranchId() != null && !request.getBranchId().isBlank()) ? request.getBranchId() : headerBranchId;
        return ResponseEntity.ok(ApiResponse.created(inventoryService.createRestockRequest(request, targetBranch, operator), "Restock request submitted to Central Warehouse"));
    }

    @PostMapping("/restock-requests/bulk")
    public ResponseEntity<ApiResponse<List<InventoryTransferDto>>> createBulkRestockRequest(
            @Valid @RequestBody CreateBulkRestockRequest request,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String headerBranchId,
            @RequestHeader(value = "X-User-Name", defaultValue = "ADMIN") String operator) {
        String targetBranch = (request.getBranchId() != null && !request.getBranchId().isBlank()) ? request.getBranchId() : headerBranchId;
        return ResponseEntity.ok(ApiResponse.created(inventoryService.createBulkRestockRequest(request, targetBranch, operator), "Bulk restock requisition submitted to Central Warehouse"));
    }

    @PutMapping("/transfers/{id}/status")
    public ResponseEntity<ApiResponse<InventoryTransferDto>> updateTransferStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTransferStatusRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles,
            @RequestHeader(value = "X-User-Name", defaultValue = "ADMIN") String operator) {
        // Only Super Admin can approve, dispatch from Central Warehouse, or change status
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Super Admin can approve or dispatch warehouse restock transfers"));
        }
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.updateTransferStatus(id, request, operator), "Transfer status updated"));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<StockTransactionDto>>> getTransactions(
            @RequestParam(required = false) String branchId,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String headerBranchId) {
        String targetBranch = (branchId != null && !branchId.isBlank() && !"ALL".equalsIgnoreCase(branchId)) ? branchId
                : (headerBranchId != null && !headerBranchId.isBlank() && !"ALL".equalsIgnoreCase(headerBranchId) ? headerBranchId : null);
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getTransactions(targetBranch), "Stock transactions retrieved"));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<InventorySummaryDto>> getSummary(
            @RequestParam(required = false) String branchId,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String headerBranchId) {
        String targetBranch = (branchId != null && !branchId.isBlank() && !"ALL".equalsIgnoreCase(branchId)) ? branchId
                : (headerBranchId != null && !headerBranchId.isBlank() && !"ALL".equalsIgnoreCase(headerBranchId) ? headerBranchId : null);
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getSummary(targetBranch), "Inventory summary retrieved"));
    }
}
