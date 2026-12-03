package com.ahmed.UserManagement.repositories;

import com.ahmed.UserManagement.entities.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface auditLogRepository extends JpaRepository<AuditLog, Long> {
}