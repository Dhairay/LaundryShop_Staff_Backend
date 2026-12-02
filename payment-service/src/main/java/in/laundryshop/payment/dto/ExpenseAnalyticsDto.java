package in.laundryshop.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseAnalyticsDto {
    private BigDecimal totalExpenses;
    private BigDecimal waterTotal;
    private BigDecimal electricityTotal;
    private BigDecimal staffWagesTotal;
    private BigDecimal advertisementTotal;
    private BigDecimal maintenanceTotal;
    private BigDecimal rentTotal;
    private BigDecimal otherExtraTotal;
    private BigDecimal totalRevenue;
    private BigDecimal netOperatingProfit;
    private double profitMarginPercentage;
    private long totalTransactionsCount;
    private List<CategoryBreakdownDto> categoryBreakdown;
}
