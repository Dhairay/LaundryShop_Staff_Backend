package in.laundryshop.auth.service;

import in.laundryshop.auth.dto.AuthResponse;
import in.laundryshop.auth.dto.CreateUserRequest;
import in.laundryshop.auth.dto.LoginRequest;
import in.laundryshop.auth.dto.UpdateUserRequest;
import in.laundryshop.auth.dto.UserResponse;
import in.laundryshop.auth.entity.BranchEntity;
import in.laundryshop.auth.entity.RoleEntity;
import in.laundryshop.auth.entity.UserEntity;
import in.laundryshop.auth.repository.BranchRepository;
import in.laundryshop.auth.repository.RoleRepository;
import in.laundryshop.auth.repository.UserRepository;
import in.laundryshop.common.exception.BusinessException;
import in.laundryshop.common.exception.ResourceNotFoundException;
import in.laundryshop.common.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String identifier = request.getUsername().trim();
        UserEntity user = userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .or(() -> userRepository.findByPhone(identifier))
                .orElseThrow(() -> new BusinessException("Invalid credentials", HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS"));

        if (!user.isActive()) {
            throw new BusinessException("User account is deactivated. Contact Administrator.", HttpStatus.FORBIDDEN, "ACCOUNT_INACTIVE");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("Invalid credentials", HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
        }

        List<String> roles = user.getRoles().stream()
                .map(RoleEntity::getRoles)
                .collect(Collectors.toList());

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getBranchId(), roles);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .branchId(user.getBranchId())
                .roles(roles)
                .build();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest req) {
        String username = req.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("Username '" + username + "' is already taken", HttpStatus.CONFLICT, "USERNAME_EXISTS");
        }
        String phone = req.getPhone().trim();
        if (userRepository.existsByPhone(phone)) {
            throw new BusinessException("Phone number '" + phone + "' is already registered", HttpStatus.CONFLICT, "PHONE_EXISTS");
        }

        String targetRole = req.getRole().trim().toUpperCase();
        RoleEntity role = roleRepository.findByRoles(targetRole)
                .orElseThrow(() -> new BusinessException("Invalid role: " + targetRole, HttpStatus.BAD_REQUEST, "INVALID_ROLE"));

        String branchId = req.getBranchId() != null && !req.getBranchId().isBlank() && !"UNASSIGNED".equalsIgnoreCase(req.getBranchId())
                ? req.getBranchId().trim().toUpperCase()
                : null;

        String email = req.getEmail() != null && !req.getEmail().isBlank()
                ? req.getEmail().trim()
                : username.toLowerCase() + "@laundryshop.in";

        UserEntity user = UserEntity.builder()
                .username(username)
                .fullName(req.getFullName().trim())
                .passwordHash(passwordEncoder.encode(req.getPassword().trim()))
                .phone(phone)
                .email(email)
                .branchId(branchId)
                .active(true)
                .build();

        user.getRoles().add(role);
        UserEntity saved = userRepository.save(user);

        // If creating a Branch Admin, link to the branch if branchId was provided
        if ("ADMIN".equals(targetRole) && branchId != null) {
            branchRepository.findById(branchId).ifPresent(b -> {
                b.setAdminUserId(saved.getId());
                branchRepository.save(b);
            });
        }

        return toUserResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsers(String branchId, String role) {
        return userRepository.findAll().stream()
                .filter(u -> branchId == null || branchId.isBlank() || "ALL".equalsIgnoreCase(branchId) || branchId.equalsIgnoreCase(u.getBranchId()))
                .filter(u -> role == null || role.isBlank() || "ALL".equalsIgnoreCase(role) || u.getRoles().stream().anyMatch(r -> role.equalsIgnoreCase(r.getRoles())))
                .map(this::toUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse updateUser(UUID id, UpdateUserRequest req, String operatorRoles, String operatorBranchId) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        boolean callerIsSuperAdmin = operatorRoles != null && operatorRoles.contains("SUPER_ADMIN");
        boolean targetIsSuperAdmin = user.getRoles().stream().anyMatch(r -> "SUPER_ADMIN".equalsIgnoreCase(r.getRoles()));
        boolean targetIsAdmin = user.getRoles().stream().anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getRoles()));

        if (!callerIsSuperAdmin) {
            if (targetIsSuperAdmin || targetIsAdmin) {
                throw new BusinessException("Only Super Admin can update Admin accounts", HttpStatus.FORBIDDEN, "FORBIDDEN");
            }
            if (operatorBranchId != null && !operatorBranchId.isBlank()
                    && (user.getBranchId() == null || !operatorBranchId.equalsIgnoreCase(user.getBranchId()))) {
                throw new BusinessException("Branch Admin can only update staff assigned to their branch", HttpStatus.FORBIDDEN, "FORBIDDEN");
            }
        }

        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            user.setFullName(req.getFullName().trim());
        }

        if (req.getPhone() != null && !req.getPhone().isBlank()) {
            String newPhone = req.getPhone().trim();
            userRepository.findByPhone(newPhone).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new BusinessException("Phone number '" + newPhone + "' is already registered", HttpStatus.CONFLICT, "PHONE_EXISTS");
                }
            });
            user.setPhone(newPhone);
        }

        if (req.getEmail() != null) {
            String trimmedEmail = req.getEmail().trim();
            if (trimmedEmail.isBlank()) {
                user.setEmail(null);
            } else {
                userRepository.findByEmail(trimmedEmail).ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BusinessException("Email '" + trimmedEmail + "' is already registered", HttpStatus.CONFLICT, "EMAIL_EXISTS");
                    }
                });
                user.setEmail(trimmedEmail);
            }
        }

        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(req.getPassword().trim()));
        }

        String oldBranchId = user.getBranchId();
        if (callerIsSuperAdmin && req.getBranchId() != null) {
            String nextBranch = req.getBranchId().trim();
            String resolvedBranch = (nextBranch.isBlank() || "UNASSIGNED".equalsIgnoreCase(nextBranch))
                    ? null
                    : nextBranch.toUpperCase();
            user.setBranchId(resolvedBranch);
        }

        if (callerIsSuperAdmin && req.getRole() != null && !req.getRole().isBlank() && !targetIsSuperAdmin) {
            String targetRole = req.getRole().trim().toUpperCase();
            RoleEntity role = roleRepository.findByRoles(targetRole)
                    .orElseThrow(() -> new BusinessException("Invalid role: " + targetRole, HttpStatus.BAD_REQUEST, "INVALID_ROLE"));
            user.getRoles().clear();
            user.getRoles().add(role);
        }

        if (req.getActive() != null) {
            user.setActive(req.getActive());
        }

        UserEntity saved = userRepository.save(user);

        // Keep branch.adminUserId consistent when an ADMIN changes branches
        boolean nowAdmin = saved.getRoles().stream().anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getRoles()));
        if (oldBranchId != null && !oldBranchId.equalsIgnoreCase(saved.getBranchId())) {
            branchRepository.findById(oldBranchId).ifPresent(b -> {
                if (saved.getId().equals(b.getAdminUserId())) {
                    b.setAdminUserId(null);
                    branchRepository.save(b);
                }
            });
        }
        if (nowAdmin && saved.getBranchId() != null && !saved.getBranchId().equalsIgnoreCase(oldBranchId)) {
            branchRepository.findById(saved.getBranchId()).ifPresent(b -> {
                b.setAdminUserId(saved.getId());
                branchRepository.save(b);
            });
        }

        return toUserResponse(saved);
    }

    @Transactional
    public UserResponse updateUserStatus(UUID id, boolean active, String operatorRoles, String operatorUsername, String operatorBranchId) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (!active && operatorUsername != null && !operatorUsername.isBlank()
                && operatorUsername.equalsIgnoreCase(user.getUsername())) {
            throw new BusinessException("You cannot deactivate your own account", HttpStatus.BAD_REQUEST, "SELF_DEACTIVATE_BLOCKED");
        }

        boolean callerIsSuperAdmin = operatorRoles != null && operatorRoles.contains("SUPER_ADMIN");
        boolean targetIsSuperAdmin = user.getRoles().stream().anyMatch(r -> "SUPER_ADMIN".equalsIgnoreCase(r.getRoles()));
        boolean targetIsAdmin = user.getRoles().stream().anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getRoles()));

        if (targetIsSuperAdmin && !active) {
            throw new BusinessException("Super Admin account cannot be deactivated", HttpStatus.FORBIDDEN, "FORBIDDEN");
        }

        if (!callerIsSuperAdmin) {
            if (targetIsAdmin) {
                throw new BusinessException("Only Super Admin can deactivate or restore Branch Admin accounts", HttpStatus.FORBIDDEN, "FORBIDDEN");
            }
            if (operatorBranchId != null && !operatorBranchId.isBlank()
                    && (user.getBranchId() == null || !operatorBranchId.equalsIgnoreCase(user.getBranchId()))) {
                throw new BusinessException("Branch Admin can only manage staff assigned to their branch", HttpStatus.FORBIDDEN, "FORBIDDEN");
            }
        }

        user.setActive(active);
        return toUserResponse(userRepository.save(user));
    }

    private UserResponse toUserResponse(UserEntity user) {
        return UserResponse.builder()
                .id(user.getId())
                .branchId(user.getBranchId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .fullName(user.getFullName())
                .active(user.isActive())
                .roles(user.getRoles().stream().map(RoleEntity::getRoles).collect(Collectors.toList()))
                .build();
    }
}
