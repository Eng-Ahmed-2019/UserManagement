package com.ahmed.UserManagement.entities;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.time.Instant;
import java.util.ArrayList;
import jakarta.persistence.Id;
import lombok.NoArgsConstructor;
import jakarta.persistence.Index;
import lombok.AllArgsConstructor;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.OneToMany;
import jakarta.persistence.FetchType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users", indexes = {
                @Index(name = "idx_student_first_name", columnList = "user_name", unique = true)
}, uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_email", columnNames = "email")
})
public class AppUser {

        @Id
        @Column(name = "user_id")
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "user_name", nullable = false, unique = true, length = 50)
        private String userName;

        @Email
        @Column(nullable = false, unique = true, length = 100)
        private String email;

        @Column(nullable = false, length = 255)
        private String password;

        @Column(name = "full_name", nullable = false, length = 30)
        private String fullName;

        @Column(name = "isActive", nullable = false)
        private boolean enabled;

        @Column(nullable = false)
        private Instant createdAt;

        @Column(nullable = false)
        private Instant updatedAt;

        @OneToMany(mappedBy = "users", fetch = FetchType.LAZY)
        private List<User_Roles> user_roles = new ArrayList<>();

        @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
        private List<Account> accounts = new ArrayList<>();

        @PrePersist
        protected void onCreate() {
                createdAt = Instant.now();
                updatedAt = Instant.now();
        }

        @PreUpdate
        protected void onUpdate() {
                updatedAt = Instant.now();
        }
}