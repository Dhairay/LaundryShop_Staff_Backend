package in.laundryshop.order.engine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class NearestBranchResolver {

    private final JdbcTemplate jdbcTemplate;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BranchGeoInfo {
        private String id;
        private String name;
        private String code;
        private Double latitude;
        private Double longitude;
        private String servicePincodes;
        private Double maxRadiusKm;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResolvedBranchResult {
        private String branchId;
        private String branchName;
        private String branchCode;
        private Double distanceKm;
        private String matchMethod; // "COORDINATES", "PINCODE", "FALLBACK"
    }

    public ResolvedBranchResult resolveNearestBranch(Double customerLat, Double customerLng, String customerPincode) {
        List<BranchGeoInfo> branches = loadActiveBranches();

        if (branches.isEmpty()) {
            return ResolvedBranchResult.builder()
                    .branchId("BRANCH-001")
                    .branchName("Main Central Hub - Koramangala")
                    .branchCode("BLR-KOR")
                    .distanceKm(0.0)
                    .matchMethod("FALLBACK_NO_BRANCHES")
                    .build();
        }

        // 1. Try Coordinate-based Haversine matching
        if (customerLat != null && customerLng != null && customerLat != 0.0 && customerLng != 0.0) {
            BranchGeoInfo closest = null;
            double minDistance = Double.MAX_VALUE;

            for (BranchGeoInfo branch : branches) {
                if (branch.getLatitude() != null && branch.getLongitude() != null) {
                    double dist = calculateHaversineDistanceKm(customerLat, customerLng, branch.getLatitude(), branch.getLongitude());
                    double maxRadius = branch.getMaxRadiusKm() != null ? branch.getMaxRadiusKm() : 15.0;

                    if (dist < minDistance && dist <= maxRadius) {
                        minDistance = dist;
                        closest = branch;
                    }
                }
            }

            if (closest != null) {
                log.info("Nearest branch resolved by coordinates ({}, {}): {} ({}) - Distance: {} km",
                        customerLat, customerLng, closest.getName(), closest.getId(), String.format("%.2f", minDistance));
                return ResolvedBranchResult.builder()
                        .branchId(closest.getId())
                        .branchName(closest.getName())
                        .branchCode(closest.getCode())
                        .distanceKm(Math.round(minDistance * 100.0) / 100.0)
                        .matchMethod("COORDINATES")
                        .build();
            }
        }

        // 2. Try Pincode matching
        if (customerPincode != null && !customerPincode.isBlank()) {
            String cleanPin = customerPincode.replaceAll("[^0-9]", "");
            for (BranchGeoInfo branch : branches) {
                if (branch.getServicePincodes() != null && branch.getServicePincodes().contains(cleanPin)) {
                    log.info("Nearest branch resolved by pincode {}: {} ({})", cleanPin, branch.getName(), branch.getId());
                    return ResolvedBranchResult.builder()
                        .branchId(branch.getId())
                        .branchName(branch.getName())
                        .branchCode(branch.getCode())
                        .distanceKm(0.0)
                        .matchMethod("PINCODE")
                        .build();
                }
            }
        }

        // 3. Fallback: Default to primary central hub (BRANCH-001) or first active branch
        BranchGeoInfo fallback = branches.stream()
                .filter(b -> "BRANCH-001".equalsIgnoreCase(b.getId()))
                .findFirst()
                .orElse(branches.get(0));

        log.info("Nearest branch fallback to default: {} ({})", fallback.getName(), fallback.getId());
        return ResolvedBranchResult.builder()
                .branchId(fallback.getId())
                .branchName(fallback.getName())
                .branchCode(fallback.getCode())
                .distanceKm(0.0)
                .matchMethod("DEFAULT_FALLBACK")
                .build();
    }

    private List<BranchGeoInfo> loadActiveBranches() {
        String sql = "SELECT id, name, code, latitude, longitude, service_pincodes, max_delivery_radius_km " +
                "FROM branches WHERE active = true";
        return jdbcTemplate.query(sql, (rs, rowNum) -> BranchGeoInfo.builder()
                .id(rs.getString("id"))
                .name(rs.getString("name"))
                .code(rs.getString("code"))
                .latitude(rs.getObject("latitude") != null ? rs.getDouble("latitude") : null)
                .longitude(rs.getObject("longitude") != null ? rs.getDouble("longitude") : null)
                .servicePincodes(rs.getString("service_pincodes"))
                .maxRadiusKm(rs.getObject("max_delivery_radius_km") != null ? rs.getDouble("max_delivery_radius_km") : 15.0)
                .build());
    }

    private double calculateHaversineDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth radius in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
