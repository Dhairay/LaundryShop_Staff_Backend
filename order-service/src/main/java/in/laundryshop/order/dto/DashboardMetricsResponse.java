package in.laundryshop.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardMetricsResponse {
    private long todayOrdersCount;
    private BigDecimal todayRevenue;
    private long processingCount;
    private long readyCount;
    private long paymentPendingCount;
    private long pendingPickupsCount;
    private long pendingDropsCount;
    private long totalOrdersCount;
}
