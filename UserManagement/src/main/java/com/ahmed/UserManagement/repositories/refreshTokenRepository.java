package com.ahmed.UserManagement.repositories;

import java.util.Optional;
import com.ahmed.UserManagement.entities.RefreshToken;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface refreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @EntityGraph(attributePaths = {
            "user",
            "user.user_roles",
            "user.user_roles.roles"
    })
    Optional<RefreshToken> findBytokenHash(String tokenHash);
}