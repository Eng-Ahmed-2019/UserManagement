package com.ahmed.UserManagement.entities;

import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import jakarta.persistence.Id;
import lombok.NoArgsConstructor;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_event_type", columnList = "event_type"),
        @Index(name = "idx_audit_created_at", columnList = "created_at"),
        @Index(name = "idx_audit_target_user", columnList = "target_user_id")
})
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_type", nullable = false, length = 30)
    private String eventType;

    @Column(name = "performed_by", length = 50)
    private String performedBy;

    @Column(name = "target_user_id")
    private Long targetUserId;

    @Column(name = "target_username", length = 50)
    private String targetUsername;

    @Column(name = "old_roles", columnDefinition = "TEXT")
    private String oldRoles;

    @Column(name = "new_roles", columnDefinition = "TEXT")
    private String newRoles;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    // @PrePersist
    // protected void onCreate() {
    // if (createdAt == null) {
    // createdAt = Instant.now();
    // }
    // }
}