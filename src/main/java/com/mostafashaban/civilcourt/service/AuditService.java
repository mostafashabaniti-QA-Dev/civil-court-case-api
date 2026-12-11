package com.mostafashaban.civilcourt.service;

import com.mostafashaban.civilcourt.domain.AuditLog;
import com.mostafashaban.civilcourt.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Writes the audit trail. Called by the service layer on every case-changing action,
 * inside the same transaction, so a failed change leaves no audit row behind.
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(String action, String entityType, Long entityId, String details) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String actorUsername = authentication == null ? "anonymous" : authentication.getName();
        String actorRole = authentication == null ? "UNKNOWN" : authentication.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.startsWith("ROLE_") ? authority.substring(5) : authority)
                .orElse("UNKNOWN");

        auditLogRepository.save(new AuditLog(actorUsername, actorRole, action, entityType, entityId,
                details, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)));
    }
}
