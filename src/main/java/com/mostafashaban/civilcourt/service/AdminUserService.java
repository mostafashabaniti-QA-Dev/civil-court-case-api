package com.mostafashaban.civilcourt.service;

import com.mostafashaban.civilcourt.domain.AppUser;
import com.mostafashaban.civilcourt.repository.AppUserRepository;
import com.mostafashaban.civilcourt.repository.AuditLogRepository;
import com.mostafashaban.civilcourt.web.dto.AuditEntryResponse;
import com.mostafashaban.civilcourt.web.dto.CreateUserRequest;
import com.mostafashaban.civilcourt.web.dto.UpdateUserRequest;
import com.mostafashaban.civilcourt.web.dto.UserResponse;
import com.mostafashaban.civilcourt.web.error.ConflictException;
import com.mostafashaban.civilcourt.web.error.ResourceNotFoundException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Admin-only user management. */
@Service
public class AdminUserService {

    private final AppUserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final CurrentUserService currentUserService;

    public AdminUserService(AppUserRepository userRepository,
                            AuditLogRepository auditLogRepository,
                            PasswordEncoder passwordEncoder,
                            AuditService auditService,
                            CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.currentUserService = currentUserService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username '" + request.username() + "' is already taken");
        }

        AppUser user = new AppUser(request.username().trim(),
                passwordEncoder.encode(request.password()),
                request.fullName().trim(),
                request.role(),
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));

        AppUser saved = userRepository.save(user);
        auditService.record("USER_CREATED", "USER", saved.getId(),
                "Created user " + saved.getUsername() + " with role " + saved.getRole());

        return UserResponse.from(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " not found"));

        AppUser actor = currentUserService.get();
        if (user.getId().equals(actor.getId()) && Boolean.FALSE.equals(request.enabled())) {
            throw new ConflictException("An admin cannot disable their own account");
        }

        if (request.role() != null) {
            user.setRole(request.role());
        }
        if (request.enabled() != null) {
            user.setEnabled(request.enabled());
        }

        AppUser saved = userRepository.save(user);
        auditService.record("USER_UPDATED", "USER", saved.getId(),
                "role=" + saved.getRole() + ", enabled=" + saved.isEnabled());

        return UserResponse.from(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<AuditEntryResponse> recentAudit() {
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .map(AuditEntryResponse::from)
                .toList();
    }
}
