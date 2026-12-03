package com.ahmed.UserManagement.services;

import java.util.List;
import java.time.Instant;
import java.util.ArrayList;
import com.ahmed.UserManagement.entities.Role;
import org.springframework.stereotype.Service;
import com.ahmed.UserManagement.entities.AppUser;
import com.ahmed.UserManagement.entities.User_Roles;
import com.ahmed.UserManagement.dto.AuthResponseDTO;
import com.ahmed.UserManagement.dto.LoginRequestDTO;
import com.ahmed.UserManagement.dto.RegisterRequestDTO;
import org.springframework.security.core.Authentication;
import com.ahmed.UserManagement.repositories.roleRepository;
import com.ahmed.UserManagement.repositories.userRepository;
import com.ahmed.UserManagement.customDetails.CustomUserDetails;
import org.springframework.transaction.annotation.Transactional;
import com.ahmed.UserManagement.repositories.userRolesRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

@Service
@Transactional
public class AuthService {

        private final userRepository appUserRepository;
        private final PasswordEncoder passwordEncoder;
        private final AuthenticationManager authenticationManager;
        private final JwtService jwtService;
        private final roleRepository roleRepository;
        private final userRolesRepository userRolesRepository;
        private final RefreshTokenService refreshTokenService;
        private final AuditLogService auditLogService;

        public AuthService(
                        userRepository appUserRepository,
                        PasswordEncoder passwordEncoder,
                        AuthenticationManager authenticationManager,
                        JwtService jwtService,
                        roleRepository roleRepository,
                        userRolesRepository userRolesRepository,
                        RefreshTokenService refreshTokenService,
                        AuditLogService auditLogService) {

                this.appUserRepository = appUserRepository;
                this.passwordEncoder = passwordEncoder;
                this.authenticationManager = authenticationManager;
                this.jwtService = jwtService;
                this.roleRepository = roleRepository;
                this.userRolesRepository = userRolesRepository;
                this.refreshTokenService = refreshTokenService;
                this.auditLogService = auditLogService;
        }

        public AuthResponseDTO register(RegisterRequestDTO request) {

                if (appUserRepository.existsByUserName(request.getUsername())) {
                        throw new IllegalArgumentException("Username already exists");
                }

                Role defaultRole = roleRepository.findByname("ROLE_USER")
                                .orElseThrow(() -> new IllegalArgumentException("ROLE_USER not found"));

                AppUser user = new AppUser();
                user.setUserName(request.getUsername());
                user.setEmail(request.getEmail());
                user.setPassword(passwordEncoder.encode(request.getPassword()));
                user.setFullName(request.getFullname());
                user.setEnabled(true);
                // user.setCreatedAt(java.sql.Date.valueOf(LocalDate.now()));
                user.setCreatedAt(Instant.now());
                user.setUser_roles(new ArrayList<>());
                user.setAccounts(new ArrayList<>());
                AppUser savedUser = appUserRepository.save(user);

                User_Roles user_Roles = new User_Roles(
                                null,
                                savedUser,
                                defaultRole);

                userRolesRepository.save(user_Roles);

                UserDetails userDetails = CustomUserDetails.buildDetails(savedUser);

                String accessToken = jwtService.generateAccessToken(userDetails);

                String refreshToken = refreshTokenService.createRefreshToken(savedUser);

                return new AuthResponseDTO(
                                accessToken,
                                refreshToken,
                                savedUser.getUserName(),
                                List.of(defaultRole.getName()));
        }

        public AuthResponseDTO login(LoginRequestDTO request, String ipAddress) {

                Authentication authentication;

                try {
                        authentication = authenticationManager.authenticate(
                                        new UsernamePasswordAuthenticationToken(
                                                        request.getUsername(),
                                                        request.getPassword()));
                } catch (AuthenticationException exception) {
                        auditLogService.logLoginAttempts(
                                        request.getUsername(),
                                        ipAddress,
                                        false,
                                        "Invalid username or password");

                        throw exception;
                }

                UserDetails userDetails = (UserDetails) authentication.getPrincipal();

                AppUser user = appUserRepository.findByUserName(
                                userDetails.getUsername())
                                .orElseThrow(() -> new IllegalArgumentException("Invali username or password"));

                auditLogService.logLoginAttempts(
                                user.getUserName(),
                                ipAddress,
                                true,
                                "Login successful");

                String accessToken = jwtService.generateAccessToken(userDetails);

                String refreshToken = refreshTokenService.createRefreshToken(user);

                List<String> roles = user.getUser_roles()
                                .stream()
                                .map(userRole -> userRole.getRoles().getName())
                                .toList();

                return new AuthResponseDTO(
                                accessToken,
                                refreshToken,
                                user.getUserName(),
                                roles);
        }
}