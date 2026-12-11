package com.mostafashaban.civilcourt.repository;

import com.mostafashaban.civilcourt.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtAsc(String entityType, Long entityId);

    List<AuditLog> findTop100ByOrderByCreatedAtDesc();
}
