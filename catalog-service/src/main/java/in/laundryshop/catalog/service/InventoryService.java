package in.laundryshop.catalog.service;

import in.laundryshop.catalog.dto.*;
import in.laundryshop.catalog.entity.*;
import in.laundryshop.catalog.repository.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryItemRepository itemRepository;
    private final BranchStockRepository branchStockRepository;
    private final InventoryTransferRepository transferRepository;
    private final StockTransactionRepository transactionRepository;

    public List<InventoryItemDto> getAllItems(Boolean active) {
        List<InventoryItemEntity> list;
        if (active != null) {
            list = itemRepository.findByActive(active);
        } else {
            list = itemRepository.findAll();
        }
        return list.stream()
                .map(this::mapItemToDto)
                .collect(Collectors.toList());
    }

    public List<InventoryItemDto> getAllItems() {
        return getAllItems(null);
    }

    @Transactional
    public InventoryItemDto updateItem(UUID itemId, UpdateInventoryItemRequest request) {
        InventoryItemEntity item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found with id: " + itemId));

        if (request.getName() != null && !request.getName().isBlank()) {
            item.setName(request.getName().trim());
        }
        if (request.getCategory() != null && !request.getCategory().isBlank()) {
            item.setCategory(request.getCategory().toUpperCase().trim());
        }
        if (request.getUnit() != null && !request.getUnit().isBlank()) {
            item.setUnit(request.getUnit().toUpperCase().trim());
        }
        if (request.getUnitCost() != null) {
            item.setUnitCost(request.getUnitCost());
        }
        if (request.getDefaultMinAlertLevel() != null) {
            item.setDefaultMinAlertLevel(request.getDefaultMinAlertLevel());
        }
        if (request.getDescription() != null) {
            item.setDescription(request.getDescription().trim());
        }
        if (request.getActive() != null) {
            item.setActive(request.getActive());
        }

        InventoryItemEntity saved = itemRepository.save(item);
        return mapItemToDto(saved);
    }

    @Transactional
    public InventoryItemDto softDeleteItem(UUID itemId) {
        InventoryItemEntity item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found with id: " + itemId));
        item.setActive(false);
        InventoryItemEntity saved = itemRepository.save(item);
        return mapItemToDto(saved);
    }

    @Transactional
    public InventoryItemDto createItem(CreateInventoryItemRequest request) {
        if (itemRepository.findBySku(request.getSku()).isPresent()) {
            throw new IllegalArgumentException("SKU already exists: " + request.getSku());
        }

        InventoryItemEntity entity = InventoryItemEntity.builder()
                .sku(request.getSku().toUpperCase().trim())
                .name(request.getName().trim())
                .category(request.getCategory().toUpperCase().trim())
                .unit(request.getUnit().toUpperCase().trim())
                .unitCost(request.getUnitCost())
                .defaultMinAlertLevel(request.getDefaultMinAlertLevel() != null ? request.getDefaultMinAlertLevel() : BigDecimal.valueOf(10))
                .description(request.getDescription())
                .active(true)
                .build();

        InventoryItemEntity saved = itemRepository.save(entity);
        return mapItemToDto(saved);
    }

    public List<BranchStockDto> getStock(String branchId) {
        List<BranchStockEntity> list;
        if (branchId == null || branchId.isBlank() || "ALL".equalsIgnoreCase(branchId)) {
            list = branchStockRepository.findAll();
        } else {
            list = branchStockRepository.findByBranchId(branchId);
        }

        return list.stream()
                .map(this::mapStockToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public BranchStockDto adjustStock(AdjustStockRequest request, String operator) {
        InventoryItemEntity item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));

        BranchStockEntity stock = branchStockRepository.findByBranchIdAndItemId(request.getBranchId(), request.getItemId())
                .orElseGet(() -> BranchStockEntity.builder()
                        .branchId(request.getBranchId())
                        .item(item)
                        .quantity(BigDecimal.ZERO)
                        .reorderThreshold(request.getReorderThreshold() != null ? request.getReorderThreshold() : item.getDefaultMinAlertLevel())
                        .build());

        BigDecimal previousQty = stock.getQuantity() != null ? stock.getQuantity() : BigDecimal.ZERO;
        BigDecimal change = request.getQuantity();
        BigDecimal newQty;

        String type = request.getTransactionType().toUpperCase();
        if ("USAGE_CONSUMPTION".equals(type)) {
            change = change.abs().negate();
            newQty = previousQty.add(change);
            if (newQty.compareTo(BigDecimal.ZERO) < 0) {
                newQty = BigDecimal.ZERO;
            }
        } else if ("PURCHASE_RESTOCK".equals(type)) {
            change = change.abs();
            newQty = previousQty.add(change);
            stock.setLastRestockedAt(Instant.now());
        } else if ("AUDIT_ADJUSTMENT".equals(type)) {
            // direct quantity set or delta
            newQty = change.compareTo(BigDecimal.ZERO) >= 0 ? change : previousQty.add(change);
            change = newQty.subtract(previousQty);
        } else {
            newQty = previousQty.add(change);
        }

        if (request.getReorderThreshold() != null) {
            stock.setReorderThreshold(request.getReorderThreshold());
        }
        stock.setQuantity(newQty);
        BranchStockEntity saved = branchStockRepository.save(stock);

        // Record transaction
        StockTransactionEntity tx = StockTransactionEntity.builder()
                .branchId(request.getBranchId())
                .item(item)
                .transactionType(type)
                .quantityChange(change)
                .balanceAfter(newQty)
                .referenceNumber(request.getReferenceNumber())
                .remarks(request.getRemarks())
                .performedBy(operator != null ? operator : "SYSTEM")
                .build();
        transactionRepository.save(tx);

        return mapStockToDto(saved);
    }

    @Transactional
    public InventoryTransferDto createTransfer(CreateTransferRequest request, String operator) {
        InventoryItemEntity item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));

        if (request.getSourceBranchId().equalsIgnoreCase(request.getTargetBranchId())) {
            throw new IllegalArgumentException("Source and target branches cannot be the same");
        }

        String transferNum = "TRF-" + (2026) + "-" + (1000 + ThreadLocalRandom.current().nextInt(9000));

        InventoryTransferEntity transfer = InventoryTransferEntity.builder()
                .transferNumber(transferNum)
                .sourceBranchId(request.getSourceBranchId())
                .targetBranchId(request.getTargetBranchId())
                .item(item)
                .quantity(request.getQuantity().abs())
                .status("PENDING")
                .notes(request.getNotes())
                .initiatedBy(operator != null ? operator : "ADMIN")
                .build();

        InventoryTransferEntity saved = transferRepository.save(transfer);
        return mapTransferToDto(saved);
    }

    @Transactional
    public InventoryTransferDto createRestockRequest(CreateRestockRequisitionRequest request, String branchId, String operator) {
        String targetBranch = request.getBranchId() != null && !request.getBranchId().isBlank() ? request.getBranchId() : branchId;
        if (targetBranch == null || targetBranch.isBlank() || "ALL".equalsIgnoreCase(targetBranch)) {
            targetBranch = "BRANCH-001";
        }

        InventoryItemEntity item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));

        String reqNum = "REQ-" + (2026) + "-" + (1000 + ThreadLocalRandom.current().nextInt(9000));
        String urgencyTag = request.getUrgency() != null && !request.getUrgency().isBlank()
                ? "[" + request.getUrgency().toUpperCase() + " URGENCY] "
                : "";
        String fullNotes = urgencyTag + (request.getNotes() != null ? request.getNotes() : "Branch restock requisition from Central Warehouse");

        InventoryTransferEntity requisition = InventoryTransferEntity.builder()
                .transferNumber(reqNum)
                .sourceBranchId("CENTRAL_WAREHOUSE")
                .targetBranchId(targetBranch)
                .item(item)
                .quantity(request.getQuantity().abs())
                .status("REQUESTED")
                .notes(fullNotes)
                .initiatedBy(operator != null ? operator : "BRANCH_ADMIN")
                .build();

        InventoryTransferEntity saved = transferRepository.save(requisition);
        return mapTransferToDto(saved);
    }

    @Transactional
    public List<InventoryTransferDto> createBulkTransfer(CreateBulkTransferRequest request, String operator) {
        if (request.getSourceBranchId().equalsIgnoreCase(request.getTargetBranchId())) {
            throw new IllegalArgumentException("Source and target branches cannot be the same");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Items list cannot be empty");
        }

        String shipmentPrefix = "SHIP-" + (2026) + "-" + (1000 + ThreadLocalRandom.current().nextInt(9000));
        List<InventoryTransferDto> results = new ArrayList<>();
        int itemIndex = 1;

        for (CreateBulkTransferRequest.BulkTransferItem line : request.getItems()) {
            if (line.getItemId() == null || line.getQuantity() == null || line.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            InventoryItemEntity item = itemRepository.findById(line.getItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Inventory item not found: " + line.getItemId()));

            String transferNum = shipmentPrefix + "-" + itemIndex++;
            String itemNotes = (request.getNotes() != null && !request.getNotes().isBlank())
                    ? request.getNotes() + (line.getNotes() != null ? " | " + line.getNotes() : "")
                    : (line.getNotes() != null ? line.getNotes() : "Bulk shipment manifest " + shipmentPrefix);

            String initialStatus = request.isAutoFulfill() ? "COMPLETED" : "IN_TRANSIT";
            BigDecimal qty = line.getQuantity().abs();

            InventoryTransferEntity transfer = InventoryTransferEntity.builder()
                    .transferNumber(transferNum)
                    .sourceBranchId(request.getSourceBranchId())
                    .targetBranchId(request.getTargetBranchId())
                    .item(item)
                    .quantity(qty)
                    .status(initialStatus)
                    .notes(itemNotes)
                    .initiatedBy(operator != null ? operator : "SUPER_ADMIN")
                    .completedBy(request.isAutoFulfill() ? (operator != null ? operator : "SUPER_ADMIN") : null)
                    .completedAt(request.isAutoFulfill() ? Instant.now() : null)
                    .build();

            InventoryTransferEntity saved = transferRepository.save(transfer);

            if (request.isAutoFulfill()) {
                // Deduct from source if real branch
                if (!"CENTRAL_WAREHOUSE".equalsIgnoreCase(request.getSourceBranchId())) {
                    BranchStockEntity sourceStock = branchStockRepository.findByBranchIdAndItemId(request.getSourceBranchId(), item.getId())
                            .orElse(null);
                    if (sourceStock != null) {
                        BigDecimal after = sourceStock.getQuantity().subtract(qty);
                        sourceStock.setQuantity(after.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : after);
                        branchStockRepository.save(sourceStock);

                        transactionRepository.save(StockTransactionEntity.builder()
                                .branchId(request.getSourceBranchId())
                                .item(item)
                                .transactionType("TRANSFER_OUT")
                                .quantityChange(qty.negate())
                                .balanceAfter(sourceStock.getQuantity())
                                .referenceNumber(transferNum)
                                .remarks("Bulk shipment dispatched to branch: " + request.getTargetBranchId())
                                .performedBy(operator)
                                .build());
                    }
                }

                // Add stock to target branch
                BranchStockEntity targetStock = branchStockRepository.findByBranchIdAndItemId(request.getTargetBranchId(), item.getId())
                        .orElseGet(() -> BranchStockEntity.builder()
                                .branchId(request.getTargetBranchId())
                                .item(item)
                                .quantity(BigDecimal.ZERO)
                                .reorderThreshold(item.getDefaultMinAlertLevel())
                                .build());

                BigDecimal previous = targetStock.getQuantity() != null ? targetStock.getQuantity() : BigDecimal.ZERO;
                BigDecimal after = previous.add(qty);
                targetStock.setQuantity(after);
                targetStock.setLastRestockedAt(Instant.now());
                branchStockRepository.save(targetStock);

                transactionRepository.save(StockTransactionEntity.builder()
                        .branchId(request.getTargetBranchId())
                        .item(item)
                        .transactionType("PURCHASE_RESTOCK")
                        .quantityChange(qty)
                        .balanceAfter(after)
                        .referenceNumber(transferNum)
                        .remarks("Received bulk shipment (" + shipmentPrefix + ") from: " + request.getSourceBranchId())
                        .performedBy(operator)
                        .build());
            }

            results.add(mapTransferToDto(saved));
        }

        return results;
    }

    @Transactional
    public List<InventoryTransferDto> createBulkRestockRequest(CreateBulkRestockRequest request, String branchId, String operator) {
        String targetBranch = request.getBranchId() != null && !request.getBranchId().isBlank() ? request.getBranchId() : branchId;
        if (targetBranch == null || targetBranch.isBlank() || "ALL".equalsIgnoreCase(targetBranch)) {
            targetBranch = "BRANCH-001";
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Items list cannot be empty");
        }

        String reqPrefix = "REQ-" + (2026) + "-" + (1000 + ThreadLocalRandom.current().nextInt(9000));
        String urgencyTag = request.getUrgency() != null && !request.getUrgency().isBlank()
                ? "[" + request.getUrgency().toUpperCase() + " URGENCY] "
                : "";
        List<InventoryTransferDto> results = new ArrayList<>();
        int itemIndex = 1;

        for (CreateBulkRestockRequest.BulkRestockItem line : request.getItems()) {
            if (line.getItemId() == null || line.getQuantity() == null || line.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            InventoryItemEntity item = itemRepository.findById(line.getItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Inventory item not found: " + line.getItemId()));

            String reqNum = reqPrefix + "-" + itemIndex++;
            String fullNotes = urgencyTag + (request.getNotes() != null ? request.getNotes() : "Bulk branch restock requisition")
                    + (line.getNotes() != null ? " (" + line.getNotes() + ")" : "");

            InventoryTransferEntity requisition = InventoryTransferEntity.builder()
                    .transferNumber(reqNum)
                    .sourceBranchId("CENTRAL_WAREHOUSE")
                    .targetBranchId(targetBranch)
                    .item(item)
                    .quantity(line.getQuantity().abs())
                    .status("REQUESTED")
                    .notes(fullNotes)
                    .initiatedBy(operator != null ? operator : "BRANCH_ADMIN")
                    .build();

            InventoryTransferEntity saved = transferRepository.save(requisition);
            results.add(mapTransferToDto(saved));
        }

        return results;
    }

    @Transactional
    public InventoryTransferDto updateTransferStatus(UUID transferId, UpdateTransferStatusRequest request, String operator) {
        InventoryTransferEntity transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new IllegalArgumentException("Transfer not found"));

        String oldStatus = transfer.getStatus();
        String newStatus = request.getStatus().toUpperCase();

        if (oldStatus.equals(newStatus)) {
            return mapTransferToDto(transfer);
        }

        InventoryItemEntity item = transfer.getItem();
        BigDecimal qty = transfer.getQuantity();

        if ("IN_TRANSIT".equals(newStatus) && ("PENDING".equals(oldStatus) || "REQUESTED".equals(oldStatus))) {
            // Deduct stock from source branch if source is a real branch
            if (!"CENTRAL_WAREHOUSE".equalsIgnoreCase(transfer.getSourceBranchId())) {
                BranchStockEntity sourceStock = branchStockRepository.findByBranchIdAndItemId(transfer.getSourceBranchId(), item.getId())
                        .orElse(null);
                if (sourceStock != null) {
                    BigDecimal current = sourceStock.getQuantity();
                    BigDecimal after = current.subtract(qty);
                    sourceStock.setQuantity(after.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : after);
                    branchStockRepository.save(sourceStock);

                    transactionRepository.save(StockTransactionEntity.builder()
                            .branchId(transfer.getSourceBranchId())
                            .item(item)
                            .transactionType("TRANSFER_OUT")
                            .quantityChange(qty.negate())
                            .balanceAfter(sourceStock.getQuantity())
                            .referenceNumber(transfer.getTransferNumber())
                            .remarks("Dispatched to branch: " + transfer.getTargetBranchId())
                            .performedBy(operator)
                            .build());
                }
            }
        } else if ("COMPLETED".equals(newStatus) || "APPROVED".equals(newStatus)) {
            // Add stock to target branch
            BranchStockEntity targetStock = branchStockRepository.findByBranchIdAndItemId(transfer.getTargetBranchId(), item.getId())
                    .orElseGet(() -> BranchStockEntity.builder()
                            .branchId(transfer.getTargetBranchId())
                            .item(item)
                            .quantity(BigDecimal.ZERO)
                            .reorderThreshold(item.getDefaultMinAlertLevel())
                            .build());

            BigDecimal previous = targetStock.getQuantity() != null ? targetStock.getQuantity() : BigDecimal.ZERO;
            BigDecimal after = previous.add(qty);
            targetStock.setQuantity(after);
            targetStock.setLastRestockedAt(Instant.now());
            branchStockRepository.save(targetStock);

            String txRemarks = "CENTRAL_WAREHOUSE".equalsIgnoreCase(transfer.getSourceBranchId())
                    ? "Dispatched & restocked from Central Warehouse (Requisition " + transfer.getTransferNumber() + ")"
                    : "Received transfer from: " + transfer.getSourceBranchId();

            transactionRepository.save(StockTransactionEntity.builder()
                    .branchId(transfer.getTargetBranchId())
                    .item(item)
                    .transactionType("PURCHASE_RESTOCK")
                    .quantityChange(qty)
                    .balanceAfter(after)
                    .referenceNumber(transfer.getTransferNumber())
                    .remarks(txRemarks)
                    .performedBy(operator)
                    .build());

            transfer.setStatus("COMPLETED");
            transfer.setCompletedAt(Instant.now());
            transfer.setCompletedBy(operator);
        } else if ("REJECTED".equals(newStatus)) {
            transfer.setStatus("REJECTED");
            if (request.getNotes() != null && !request.getNotes().isBlank()) {
                transfer.setNotes((transfer.getNotes() != null ? transfer.getNotes() + " | " : "") + "Rejected: " + request.getNotes());
            }
            transfer.setCompletedAt(Instant.now());
            transfer.setCompletedBy(operator);
        } else if ("CANCELLED".equals(newStatus)) {
            // If it was already dispatched (IN_TRANSIT), return stock back to source branch
            if ("IN_TRANSIT".equals(oldStatus) && !"CENTRAL_WAREHOUSE".equalsIgnoreCase(transfer.getSourceBranchId())) {
                BranchStockEntity sourceStock = branchStockRepository.findByBranchIdAndItemId(transfer.getSourceBranchId(), item.getId())
                        .orElse(null);
                if (sourceStock != null) {
                    sourceStock.setQuantity(sourceStock.getQuantity().add(qty));
                    branchStockRepository.save(sourceStock);

                    transactionRepository.save(StockTransactionEntity.builder()
                            .branchId(transfer.getSourceBranchId())
                            .item(item)
                            .transactionType("AUDIT_ADJUSTMENT")
                            .quantityChange(qty)
                            .balanceAfter(sourceStock.getQuantity())
                            .referenceNumber(transfer.getTransferNumber())
                            .remarks("Transfer cancelled, returned to source")
                            .performedBy(operator)
                            .build());
                }
            }
        }

        transfer.setStatus(newStatus);
        if (request.getNotes() != null && !request.getNotes().isBlank()) {
            transfer.setNotes(transfer.getNotes() != null ? transfer.getNotes() + " | " + request.getNotes() : request.getNotes());
        }

        InventoryTransferEntity updated = transferRepository.save(transfer);
        return mapTransferToDto(updated);
    }

    public List<InventoryTransferDto> getTransfers(String branchId) {
        List<InventoryTransferEntity> list;
        if (branchId == null || branchId.isBlank() || "ALL".equalsIgnoreCase(branchId)) {
            list = transferRepository.findAllByOrderByCreatedAtDesc();
        } else {
            list = transferRepository.findByBranchInvolved(branchId);
        }
        return list.stream().map(this::mapTransferToDto).collect(Collectors.toList());
    }

    public List<StockTransactionDto> getTransactions(String branchId) {
        List<StockTransactionEntity> list;
        if (branchId == null || branchId.isBlank() || "ALL".equalsIgnoreCase(branchId)) {
            list = transactionRepository.findAllByOrderByCreatedAtDesc();
        } else {
            list = transactionRepository.findByBranchIdOrderByCreatedAtDesc(branchId);
        }
        return list.stream().map(this::mapTransactionToDto).collect(Collectors.toList());
    }

    public InventorySummaryDto getSummary(String branchId) {
        List<BranchStockEntity> stocks;
        List<InventoryTransferEntity> transfers;

        if (branchId == null || branchId.isBlank() || "ALL".equalsIgnoreCase(branchId)) {
            stocks = branchStockRepository.findAll();
            transfers = transferRepository.findAll();
        } else {
            stocks = branchStockRepository.findByBranchId(branchId);
            transfers = transferRepository.findByBranchInvolved(branchId);
        }

        long lowStock = stocks.stream()
                .filter(s -> s.getQuantity().compareTo(s.getReorderThreshold()) <= 0)
                .count();

        BigDecimal totalValue = stocks.stream()
                .map(s -> s.getQuantity().multiply(s.getItem().getUnitCost()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long activeTransfers = transfers.stream()
                .filter(t -> "PENDING".equals(t.getStatus()) || "IN_TRANSIT".equals(t.getStatus()))
                .count();

        return InventorySummaryDto.builder()
                .totalItemsCount(stocks.size())
                .lowStockCount(lowStock)
                .totalStockValue(totalValue)
                .activeTransfersCount(activeTransfers)
                .build();
    }

    // Master supply catalog items are managed purely via Database & API; no hardcoded Java seeding.

    private InventoryItemDto mapItemToDto(InventoryItemEntity e) {
        return InventoryItemDto.builder()
                .id(e.getId())
                .sku(e.getSku())
                .name(e.getName())
                .category(e.getCategory())
                .unit(e.getUnit())
                .unitCost(e.getUnitCost())
                .defaultMinAlertLevel(e.getDefaultMinAlertLevel())
                .description(e.getDescription())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private BranchStockDto mapStockToDto(BranchStockEntity s) {
        InventoryItemEntity itm = s.getItem();
        BigDecimal qty = s.getQuantity() != null ? s.getQuantity() : BigDecimal.ZERO;
        BigDecimal cost = itm.getUnitCost() != null ? itm.getUnitCost() : BigDecimal.ZERO;
        boolean lowAlert = qty.compareTo(s.getReorderThreshold()) <= 0;

        return BranchStockDto.builder()
                .id(s.getId())
                .branchId(s.getBranchId())
                .itemId(itm.getId())
                .itemSku(itm.getSku())
                .itemName(itm.getName())
                .itemCategory(itm.getCategory())
                .itemUnit(itm.getUnit())
                .unitCost(cost)
                .quantity(qty)
                .reorderThreshold(s.getReorderThreshold())
                .lowStockAlert(lowAlert)
                .stockValue(qty.multiply(cost))
                .lastRestockedAt(s.getLastRestockedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }

    private InventoryTransferDto mapTransferToDto(InventoryTransferEntity t) {
        InventoryItemEntity itm = t.getItem();
        return InventoryTransferDto.builder()
                .id(t.getId())
                .transferNumber(t.getTransferNumber())
                .sourceBranchId(t.getSourceBranchId())
                .targetBranchId(t.getTargetBranchId())
                .itemId(itm.getId())
                .itemSku(itm.getSku())
                .itemName(itm.getName())
                .itemCategory(itm.getCategory())
                .itemUnit(itm.getUnit())
                .quantity(t.getQuantity())
                .status(t.getStatus())
                .notes(t.getNotes())
                .initiatedBy(t.getInitiatedBy())
                .completedBy(t.getCompletedBy())
                .createdAt(t.getCreatedAt())
                .completedAt(t.getCompletedAt())
                .build();
    }

    private StockTransactionDto mapTransactionToDto(StockTransactionEntity tx) {
        InventoryItemEntity itm = tx.getItem();
        return StockTransactionDto.builder()
                .id(tx.getId())
                .branchId(tx.getBranchId())
                .itemId(itm.getId())
                .itemSku(itm.getSku())
                .itemName(itm.getName())
                .itemUnit(itm.getUnit())
                .transactionType(tx.getTransactionType())
                .quantityChange(tx.getQuantityChange())
                .balanceAfter(tx.getBalanceAfter())
                .referenceNumber(tx.getReferenceNumber())
                .remarks(tx.getRemarks())
                .performedBy(tx.getPerformedBy())
                .createdAt(tx.getCreatedAt())
                .build();
    }
}
