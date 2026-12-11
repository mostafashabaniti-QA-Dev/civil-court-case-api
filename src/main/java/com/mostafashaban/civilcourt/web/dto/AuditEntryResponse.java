package com.mostafashaban.civilcourt.web.dto;

import com.mostafashaban.civilcourt.domain.AuditLog;

import java.time.LocalDateTime;

public record AuditEntryResponse(Long id, String actorUsername, String actorRole, String action,
                                 String entityType, Long entityId, String details,
                                 LocalDateTime createdAt) {

    public static AuditEntryResponse from(AuditLog log) {
        return new AuditEntryResponse(log.getId(), log.getActorUsername(), log.getActorRole(),
                log.getAction(), log.getEntityType(), log.getEntityId(), log.getDetails(),
                log.getCreatedAt());
    }
}
