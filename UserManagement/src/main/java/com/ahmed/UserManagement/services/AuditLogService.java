package com.ahmed.UserManagement.services;

import java.time.Instant;
import org.springframework.stereotype.Service;
import com.ahmed.UserManagement.entities.AuditLog;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.ahmed.UserManagement.repositories.auditLogRepository;

@Service
public class AuditLogService {

    private final auditLogRepository auditLogRepository;

    public AuditLogService(auditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logLoginAttempts(
            String username,
            String ipAddress,
            boolean successful,
            String details) {

        AuditLog log = new AuditLog();
        log.setEventType(successful ? "LOGIN_SUCCESS" : "LOGIN_FAILURE");
        log.setPerformedBy(username);
        log.setIpAddress(ipAddress);
        log.setDetails(details);
        log.setCreatedAt(Instant.now());

        auditLogRepository.save(log);
    }

    @Transactional
    public void logRoleChange(
            String performedBy,
            Long targetUserId,
            String targetUsername,
            String oldRoles,
            String newRoles,
            String ipAddress,
            String details) {

        AuditLog log = new AuditLog();
        log.setEventType("ROLE_CHANGE");
        log.setPerformedBy(performedBy);
        log.setTargetUserId(targetUserId);
        log.setTargetUsername(targetUsername);
        log.setIpAddress(ipAddress);
        log.setOldRoles(oldRoles);
        log.setNewRoles(newRoles);
        log.setCreatedAt(Instant.now());
        log.setDetails(details);

        auditLogRepository.save(log);
    }
}