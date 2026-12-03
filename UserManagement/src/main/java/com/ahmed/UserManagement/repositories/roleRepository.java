package com.ahmed.UserManagement.repositories;

import java.util.Optional;
import com.ahmed.UserManagement.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface roleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByname(String name);
}