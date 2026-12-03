package com.ahmed.UserManagement.initialization;

import java.time.Instant;
import java.util.ArrayList;
import com.ahmed.UserManagement.entities.Role;
import org.springframework.stereotype.Component;
import com.ahmed.UserManagement.entities.AppUser;
import org.springframework.boot.CommandLineRunner;
import com.ahmed.UserManagement.entities.User_Roles;
import com.ahmed.UserManagement.repositories.roleRepository;
import com.ahmed.UserManagement.repositories.userRepository;
import com.ahmed.UserManagement.repositories.userRolesRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
// @Order(1)
public class DataInitializer implements CommandLineRunner {

    private final userRepository userRepository;
    private final roleRepository roleRepository;
    private final userRolesRepository userRolesRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            userRepository userRepository,
            roleRepository roleRepository,
            userRolesRepository userRolesRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRolesRepository = userRolesRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (roleRepository.findByname("ROLE_USER").isEmpty()) {
            roleRepository.save(new Role(null, "ROLE_USER", null));
        }

        if (roleRepository.findByname("ROLE_ADMIN").isEmpty()) {
            roleRepository.save(new Role(null, "ROLE_ADMIN", null));
        }

        if (roleRepository.findByname("ROLE_MANAGER").isEmpty()) {
            roleRepository.save(new Role(null, "ROLE_MANAGER", null));
        }

        createUser(
                "admin",
                "admin@gmail.com",
                "Admin123456",
                "System Admin",
                "ROLE_ADMIN");

        createUser(
                "manager",
                "manager@gmail.com",
                "Manager123456",
                "System Manager",
                "ROLE_MANAGER");
    }

    private void createUser(
            String username,
            String email,
            String password,
            String fullName,
            String roleName) {

        if (userRepository.existsByUserName(username)) {
            return;
        }

        Role role = roleRepository.findByname(roleName)
                .orElseThrow(() -> new IllegalStateException(
                        roleName + " not found"));

        AppUser user = new AppUser();

        user.setUserName(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setEnabled(true);
        user.setCreatedAt(Instant.now());
        user.setUser_roles(new ArrayList<>());
        user.setAccounts(new ArrayList<>());

        AppUser savedUser = userRepository.save(user);

        User_Roles userRole = new User_Roles(
                null,
                savedUser,
                role);

        userRolesRepository.save(userRole);
    }
}