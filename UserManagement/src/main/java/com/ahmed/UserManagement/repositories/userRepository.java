package com.ahmed.UserManagement.repositories;

import java.util.Optional;
import com.ahmed.UserManagement.entities.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface userRepository extends JpaRepository<AppUser, Long> {

    boolean existsByUserName(String userName);

    boolean existsByEmail(String email);

    Optional<AppUser> findByUserName(String userName);

    boolean existsByUserNameAndIdNot(String userName, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);
}