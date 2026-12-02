package in.laundryshop.auth.service;

import in.laundryshop.auth.dto.AssignBranchAdminRequest;
import in.laundryshop.auth.dto.BranchResponse;
import in.laundryshop.auth.dto.CreateBranchRequest;
import in.laundryshop.auth.dto.UpdateBranchRequest;
import in.laundryshop.auth.dto.UserResponse;
import in.laundryshop.auth.entity.BranchEntity;
import in.laundryshop.auth.entity.RoleEntity;
import in.laundryshop.auth.entity.UserEntity;
import in.laundryshop.auth.repository.BranchRepository;
import in.laundryshop.auth.repository.UserRepository;
import in.laundryshop.common.exception.BusinessException;
import in.laundryshop.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BranchService {

    private final BranchRepository branchRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<BranchResponse> getAllBranches() {
        List<BranchEntity> branches = branchRepository.findAll();
        Map<UUID, UserEntity> userMap = userRepository.findAll().stream()
                .collect(Collectors.toMap(UserEntity::getId, u -> u, (a, b) -> a));

        return branches.stream().map(b -> {
            UserEntity admin = b.getAdminUserId() != null ? userMap.get(b.getAdminUserId()) : null;
            return BranchResponse.builder()
                    .id(b.getId())
                    .name(b.getName())
                    .code(b.getCode())
                    .address(b.getAddress())
                    .phone(b.getPhone())
                    .email(b.getEmail())
                    .adminUserId(b.getAdminUserId())
                    .adminFullName(admin != null ? admin.getFullName() : null)
                    .adminUsername(admin != null ? admin.getUsername() : null)
                    .latitude(b.getLatitude())
                    .longitude(b.getLongitude())
                    .servicePincodes(b.getServicePincodes())
                    .maxDeliveryRadiusKm(b.getMaxDeliveryRadiusKm())
                    .active(b.isActive())
                    .createdAt(b.getCreatedAt())
                    .updatedAt(b.getUpdatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BranchResponse getBranchById(String id) {
        BranchEntity b = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch", "id", id));

        UserEntity admin = b.getAdminUserId() != null
                ? userRepository.findById(b.getAdminUserId()).orElse(null)
                : null;

        return BranchResponse.builder()
                .id(b.getId())
                .name(b.getName())
                .code(b.getCode())
                .address(b.getAddress())
                .phone(b.getPhone())
                .email(b.getEmail())
                .adminUserId(b.getAdminUserId())
                .adminFullName(admin != null ? admin.getFullName() : null)
                .adminUsername(admin != null ? admin.getUsername() : null)
                .latitude(b.getLatitude())
                .longitude(b.getLongitude())
                .servicePincodes(b.getServicePincodes())
                .maxDeliveryRadiusKm(b.getMaxDeliveryRadiusKm())
                .active(b.isActive())
                .createdAt(b.getCreatedAt())
                .updatedAt(b.getUpdatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public BranchResponse findNearestBranch(Double lat, Double lng, String pincode) {
        List<BranchEntity> branches = branchRepository.findAll().stream()
                .filter(BranchEntity::isActive)
                .collect(Collectors.toList());

        if (branches.isEmpty()) {
            throw new ResourceNotFoundException("Branch", "status", "active");
        }

        // 1. Try Coordinate-based Haversine matching
        if (lat != null && lng != null) {
            BranchEntity closest = null;
            double minDistance = Double.MAX_VALUE;

            for (BranchEntity b : branches) {
                if (b.getLatitude() != null && b.getLongitude() != null) {
                    double dist = calculateDistanceKm(lat, lng, b.getLatitude(), b.getLongitude());
                    double maxRadius = b.getMaxDeliveryRadiusKm() != null ? b.getMaxDeliveryRadiusKm() : 15.0;
                    if (dist < minDistance && dist <= maxRadius) {
                        minDistance = dist;
                        closest = b;
                    }
                }
            }
            if (closest != null) {
                return getBranchById(closest.getId());
            }
        }

        // 2. Try Pincode matching
        if (pincode != null && !pincode.isBlank()) {
            String cleanPin = pincode.replaceAll("[^0-9]", "");
            for (BranchEntity b : branches) {
                if (b.getServicePincodes() != null && b.getServicePincodes().contains(cleanPin)) {
                    return getBranchById(b.getId());
                }
                if (b.getAddress() != null && b.getAddress().contains(cleanPin)) {
                    return getBranchById(b.getId());
                }
            }
        }

        // 3. Fallback to default branch (BRANCH-001 or first)
        BranchEntity fallback = branches.stream()
                .filter(b -> "BRANCH-001".equalsIgnoreCase(b.getId()))
                .findFirst()
                .orElse(branches.get(0));
        return getBranchById(fallback.getId());
    }

    private double calculateDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of Earth in KM
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    @Transactional
    public BranchResponse createBranch(CreateBranchRequest req) {
        String branchId = req.getId() != null ? req.getId().trim().toUpperCase() : "";
        if (branchId.isBlank()) {
            // Auto-increment branch ID sequentially: BRANCH-001, BRANCH-002, BRANCH-003...
            int maxId = 0;
            for (BranchEntity existing : branchRepository.findAll()) {
                String existingId = existing.getId();
                if (existingId != null && existingId.startsWith("BRANCH-")) {
                    try {
                        int num = Integer.parseInt(existingId.replace("BRANCH-", "").trim());
                        if (num > maxId) maxId = num;
                    } catch (NumberFormatException ignored) {}
                }
            }
            branchId = String.format("BRANCH-%03d", maxId + 1);
        } else if (branchRepository.existsById(branchId)) {
            throw new BusinessException("Branch with ID " + branchId + " already exists", HttpStatus.CONFLICT, "BRANCH_EXISTS");
        }

        String branchCode = req.getCode() != null && !req.getCode().isBlank()
                ? req.getCode().trim().toUpperCase()
                : generateBranchCode(req.getName(), branchId);

        if (branchRepository.existsByCode(branchCode)) {
            branchCode = branchCode + "-" + (System.currentTimeMillis() % 1000);
        }

        BranchEntity entity = BranchEntity.builder()
                .id(branchId)
                .name(req.getName())
                .code(branchCode)
                .address(req.getAddress())
                .phone(req.getPhone())
                .email(req.getEmail())
                .adminUserId(req.getAdminUserId())
                .active(true)
                .build();

        BranchEntity saved = branchRepository.save(entity);

        // If an admin user was selected, assign their branchId to this branch
        if (req.getAdminUserId() != null) {
            userRepository.findById(req.getAdminUserId()).ifPresent(u -> {
                u.setBranchId(saved.getId());
                userRepository.save(u);
            });
        }

        return getBranchById(saved.getId());
    }

    private String generateBranchCode(String name, String branchId) {
        if (name == null || name.isBlank()) return branchId.replace("BRANCH-", "BR-");
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isBlank() && Character.isLetterOrDigit(p.charAt(0))) {
                sb.append(Character.toUpperCase(p.charAt(0)));
            }
        }
        if (sb.length() < 2) {
            sb.append(name.substring(0, Math.min(3, name.length())).toUpperCase());
        }
        return sb.toString() + "-" + branchId.replace("BRANCH-", "");
    }

    @Transactional
    public BranchResponse assignAdmin(String branchId, AssignBranchAdminRequest req) {
        BranchEntity branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch", "id", branchId));

        UserEntity admin = userRepository.findById(req.getAdminUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", req.getAdminUserId()));

        branch.setAdminUserId(admin.getId());
        branchRepository.save(branch);

        // Update the admin user's branch_id
        admin.setBranchId(branch.getId());
        userRepository.save(admin);

        log.info("Assigned Branch {} to Admin User {} ({})", branch.getId(), admin.getUsername(), admin.getFullName());

        return getBranchById(branch.getId());
    }

    @Transactional
    public BranchResponse updateBranch(String id, UpdateBranchRequest req) {
        BranchEntity branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch", "id", id));

        if (req.getName() != null && !req.getName().isBlank()) {
            branch.setName(req.getName().trim());
        }

        if (req.getCode() != null && !req.getCode().isBlank()) {
            String nextCode = req.getCode().trim().toUpperCase();
            branchRepository.findByCode(nextCode).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new BusinessException("Branch code '" + nextCode + "' is already in use", HttpStatus.CONFLICT, "BRANCH_CODE_EXISTS");
                }
            });
            branch.setCode(nextCode);
        }

        if (req.getAddress() != null) {
            branch.setAddress(req.getAddress().trim());
        }
        if (req.getPhone() != null) {
            branch.setPhone(req.getPhone().trim());
        }
        if (req.getEmail() != null) {
            String trimmedEmail = req.getEmail().trim();
            branch.setEmail(trimmedEmail.isBlank() ? null : trimmedEmail);
        }

        if (req.getAdminUserId() != null) {
            UserEntity admin = userRepository.findById(req.getAdminUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", req.getAdminUserId()));
            branch.setAdminUserId(admin.getId());
            admin.setBranchId(branch.getId());
            userRepository.save(admin);
        }

        if (req.getActive() != null) {
            branch.setActive(req.getActive());
        }

        branchRepository.save(branch);
        return getBranchById(branch.getId());
    }

    @Transactional
    public BranchResponse updateBranchStatus(String id, boolean active) {
        BranchEntity branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch", "id", id));
        branch.setActive(active);
        branchRepository.save(branch);
        return getBranchById(branch.getId());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAvailableAdmins() {
        return userRepository.findAll().stream()
                .filter(UserEntity::isActive)
                .filter(u -> u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getRoles()) || "SUPER_ADMIN".equals(r.getRoles())))
                .map(u -> UserResponse.builder()
                        .id(u.getId())
                        .branchId(u.getBranchId())
                        .username(u.getUsername())
                        .email(u.getEmail())
                        .phone(u.getPhone())
                        .fullName(u.getFullName())
                        .active(u.isActive())
                        .roles(u.getRoles().stream().map(RoleEntity::getRoles).collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());
    }
}
