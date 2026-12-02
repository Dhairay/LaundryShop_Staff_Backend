package in.laundryshop.order.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.laundryshop.order.dto.OnlineOrderRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OnlineOrderLiveSyncService {

    private final OrderService orderService;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    private static final String RENDER_ORDERS_URL = "https://laundryshop-backend.onrender.com/api/orders";

    @Scheduled(fixedDelay = 6000, initialDelay = 3000)
    public void syncLiveOrdersFromWebsite() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(RENDER_ORDERS_URL))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200 || response.body() == null || response.body().isBlank()) {
                return;
            }

            List<Map<String, Object>> remoteOrders = objectMapper.readValue(
                    response.body(),
                    new TypeReference<List<Map<String, Object>>>() {}
            );

            if (remoteOrders == null || remoteOrders.isEmpty()) {
                return;
            }

            for (Map<String, Object> ro : remoteOrders) {
                String externalId = ro.get("id") != null ? ro.get("id").toString() : null;
                String mobile = ro.get("customerMobile") != null ? ro.get("customerMobile").toString() : null;

                if (externalId == null || mobile == null) {
                    continue;
                }

                // Check if already in orders table (either by internal_notes or order_number or customer_phone with same time)
                Integer count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM orders WHERE internal_notes LIKE ? OR order_number = ?",
                        Integer.class,
                        "%" + externalId + "%",
                        externalId
                );

                if (count != null && count > 0) {
                    continue; // Already synced
                }

                OnlineOrderRequest orderReq = objectMapper.convertValue(ro, OnlineOrderRequest.class);
                orderReq.setInternalNotes("Live Web Order Ref: " + externalId);

                log.info("Auto-syncing live order from laundryshop.in: {} for customer {}", externalId, orderReq.getCustomerName());
                orderService.createOnlineOrder(orderReq);
                log.info("Live order {} synced and dispatched to nearest branch", externalId);
            }
        } catch (Exception e) {
            log.warn("Live sync check warning: {}", e.getMessage());
        }
    }
}
