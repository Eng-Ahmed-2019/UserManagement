package com.ahmed.UserManagement.repositories;

import com.ahmed.UserManagement.entities.User_Roles;
import org.springframework.data.jpa.repository.JpaRepository;

public interface userRolesRepository extends JpaRepository<User_Roles, Long> {
}