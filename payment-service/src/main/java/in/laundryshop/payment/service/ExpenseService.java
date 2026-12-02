package in.laundryshop.payment.service;

import in.laundryshop.payment.dto.*;
import in.laundryshop.payment.entity.ExpenseEntity;
import in.laundryshop.payment.repository.ExpenseRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<ExpenseDto> getExpenses(String branchId, String category, LocalDate startDate, LocalDate endDate) {
        return expenseRepository.searchExpenses(branchId, category, startDate, endDate).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ExpenseDto createExpense(CreateExpenseRequest request, String operator) {
        ExpenseEntity entity = ExpenseEntity.builder()
                .branchId(request.getBranchId())
                .category(request.getCategory().toUpperCase().trim())
                .title(request.getTitle().trim())
                .amount(request.getAmount())
                .expenseDate(request.getExpenseDate() != null ? request.getExpenseDate() : LocalDate.now())
                .paymentMode(request.getPaymentMode() != null ? request.getPaymentMode().toUpperCase().trim() : "CASH")
                .vendorName(request.getVendorName())
                .referenceNumber(request.getReferenceNumber())
                .notes(request.getNotes())
                .recordedBy(operator != null ? operator : "ADMIN")
                .build();

        ExpenseEntity saved = expenseRepository.save(entity);
        return mapToDto(saved);
    }

    @Transactional
    public ExpenseDto updateExpense(UUID id, CreateExpenseRequest request, String operator) {
        ExpenseEntity entity = expenseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found"));

        entity.setBranchId(request.getBranchId());
        entity.setCategory(request.getCategory().toUpperCase().trim());
        entity.setTitle(request.getTitle().trim());
        entity.setAmount(request.getAmount());
        entity.setExpenseDate(request.getExpenseDate());
        if (request.getPaymentMode() != null) entity.setPaymentMode(request.getPaymentMode().toUpperCase().trim());
        entity.setVendorName(request.getVendorName());
        entity.setReferenceNumber(request.getReferenceNumber());
        entity.setNotes(request.getNotes());
        entity.setRecordedBy(operator);

        return mapToDto(expenseRepository.save(entity));
    }

    @Transactional
    public void deleteExpense(UUID id) {
        expenseRepository.deleteById(id);
    }

    public ExpenseAnalyticsDto getAnalytics(String branchId, LocalDate startDate, LocalDate endDate) {
        List<ExpenseEntity> list = expenseRepository.searchExpenses(branchId, null, startDate, endDate);

        BigDecimal totalExpenses = BigDecimal.ZERO;
        BigDecimal waterTotal = BigDecimal.ZERO;
        BigDecimal electricityTotal = BigDecimal.ZERO;
        BigDecimal staffWagesTotal = BigDecimal.ZERO;
        BigDecimal advertisementTotal = BigDecimal.ZERO;
        BigDecimal maintenanceTotal = BigDecimal.ZERO;
        BigDecimal rentTotal = BigDecimal.ZERO;
        BigDecimal otherTotal = BigDecimal.ZERO;

        Map<String, BigDecimal> categorySums = new HashMap<>();
        Map<String, Long> categoryCounts = new HashMap<>();

        for (ExpenseEntity e : list) {
            BigDecimal amt = e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO;
            totalExpenses = totalExpenses.add(amt);

            String cat = e.getCategory();
            categorySums.put(cat, categorySums.getOrDefault(cat, BigDecimal.ZERO).add(amt));
            categoryCounts.put(cat, categoryCounts.getOrDefault(cat, 0L) + 1L);

            switch (cat) {
                case "WATER":
                    waterTotal = waterTotal.add(amt);
                    break;
                case "ELECTRICITY":
                    electricityTotal = electricityTotal.add(amt);
                    break;
                case "STAFF_WAGES":
                    staffWagesTotal = staffWagesTotal.add(amt);
                    break;
                case "ADVERTISEMENT":
                    advertisementTotal = advertisementTotal.add(amt);
                    break;
                case "MAINTENANCE":
                    maintenanceTotal = maintenanceTotal.add(amt);
                    break;
                case "RENT_FACILITY":
                    rentTotal = rentTotal.add(amt);
                    break;
                default:
                    otherTotal = otherTotal.add(amt);
                    break;
            }
        }

        // Build Breakdown list
        List<CategoryBreakdownDto> breakdown = new ArrayList<>();
        Map<String, String> labels = Map.of(
                "WATER", "Water Supply & Tanker",
                "ELECTRICITY", "Electricity & Power",
                "STAFF_WAGES", "Staff & Labor Wages",
                "ADVERTISEMENT", "Marketing & Advertisement",
                "MAINTENANCE", "Machine & Boiler Maintenance",
                "RENT_FACILITY", "Shop & Facility Rent",
                "PACKAGING_SUPPLIES", "Packaging & Bags",
                "OTHER_EXTRA", "Extra & Miscellaneous"
        );

        for (Map.Entry<String, BigDecimal> entry : categorySums.entrySet()) {
            String cat = entry.getKey();
            BigDecimal catAmt = entry.getValue();
            double pct = totalExpenses.compareTo(BigDecimal.ZERO) > 0 ?
                    catAmt.multiply(BigDecimal.valueOf(100)).divide(totalExpenses, 2, RoundingMode.HALF_UP).doubleValue() : 0.0;

            breakdown.add(CategoryBreakdownDto.builder()
                    .category(cat)
                    .label(labels.getOrDefault(cat, cat))
                    .totalAmount(catAmt)
                    .percentage(pct)
                    .count(categoryCounts.getOrDefault(cat, 0L))
                    .build());
        }
        breakdown.sort((a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()));

        // Query total revenue from orders table or payment_records
        BigDecimal totalRevenue = BigDecimal.ZERO;
        try {
            String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE current_status != 'CANCELLED'";
            if (branchId != null && !branchId.isBlank() && !"ALL".equalsIgnoreCase(branchId)) {
                sql += " AND UPPER(TRIM(branch_id)) = UPPER(TRIM('" + branchId.replace("'", "''") + "'))";
            }
            totalRevenue = jdbcTemplate.queryForObject(sql, BigDecimal.class);
            if (totalRevenue == null || totalRevenue.compareTo(BigDecimal.ZERO) == 0) {
                // Secondary fallback: sum from successful payment_records
                try {
                    String pSql = "SELECT COALESCE(SUM(amount), 0) FROM payment_records WHERE status = 'SUCCESS'";
                    BigDecimal pRev = jdbcTemplate.queryForObject(pSql, BigDecimal.class);
                    if (pRev != null && pRev.compareTo(BigDecimal.ZERO) > 0) {
                        totalRevenue = pRev;
                    }
                } catch (Exception ignored) {}
            }
            if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;
        } catch (Exception ex) {
            log.warn("Could not query orders/payments table for revenue: {}", ex.getMessage());
        }

        BigDecimal netProfit = totalRevenue.subtract(totalExpenses);
        double margin = totalRevenue.compareTo(BigDecimal.ZERO) > 0 ?
                netProfit.multiply(BigDecimal.valueOf(100)).divide(totalRevenue, 2, RoundingMode.HALF_UP).doubleValue() : 0.0;

        return ExpenseAnalyticsDto.builder()
                .totalExpenses(totalExpenses)
                .waterTotal(waterTotal)
                .electricityTotal(electricityTotal)
                .staffWagesTotal(staffWagesTotal)
                .advertisementTotal(advertisementTotal)
                .maintenanceTotal(maintenanceTotal)
                .rentTotal(rentTotal)
                .otherExtraTotal(otherTotal)
                .totalRevenue(totalRevenue)
                .netOperatingProfit(netProfit)
                .profitMarginPercentage(margin)
                .totalTransactionsCount(list.size())
                .categoryBreakdown(breakdown)
                .build();
    }

    // Default expenses seeding removed: Expenses are recorded dynamically by Branch/Super Admin

    private ExpenseDto mapToDto(ExpenseEntity e) {
        return ExpenseDto.builder()
                .id(e.getId())
                .branchId(e.getBranchId())
                .category(e.getCategory())
                .title(e.getTitle())
                .amount(e.getAmount())
                .expenseDate(e.getExpenseDate())
                .paymentMode(e.getPaymentMode())
                .vendorName(e.getVendorName())
                .referenceNumber(e.getReferenceNumber())
                .notes(e.getNotes())
                .recordedBy(e.getRecordedBy())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
