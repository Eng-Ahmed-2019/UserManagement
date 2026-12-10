package com.ahmed.UserManagement.services;

import java.util.List;
import java.util.ArrayList;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import com.ahmed.UserManagement.entities.Role;
import org.springframework.data.domain.Pageable;
import com.ahmed.UserManagement.entities.AppUser;
import com.ahmed.UserManagement.dto.UserRequestDto;
import com.ahmed.UserManagement.dto.UserResponseDto;
import com.ahmed.UserManagement.entities.User_Roles;
import org.springframework.security.core.Authentication;
import com.ahmed.UserManagement.dto.UpdateRolesRequestDto;
import com.ahmed.UserManagement.repositories.roleRepository;
import com.ahmed.UserManagement.repositories.userRepository;
import com.ahmed.UserManagement.repositories.accountRepository;
import org.springframework.transaction.annotation.Transactional;
import com.ahmed.UserManagement.repositories.userRolesRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
@Transactional
public class UserService {
    private final userRepository userRepository;
    private final roleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final accountRepository accountRepository;
    private final userRolesRepository userRolesRepository;
    private final AccountService accountService;

    public UserService(
            userRepository userRepository,
            roleRepository roleRepository,
            userRolesRepository userRolesRepository,
            PasswordEncoder passwordEncoder,
            accountRepository accountRepository,
            AuditLogService auditLogService,
            AccountService accountService) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountRepository = accountRepository;
        this.auditLogService = auditLogService;
        this.userRolesRepository = userRolesRepository;
        this.accountService = accountService;
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toRespnseDto);
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        AppUser user = this.userRepository.findById(id)
                .orElseThrow(() -> {
                    throw new RuntimeException("User not found");
                });

        return toRespnseDto(user);
    }

    public UserResponseDto createUser(UserRequestDto dto) {

        if (dto.getCurrency() == null || dto.getCurrency().isBlank()) {
            throw new IllegalArgumentException("Currency is required");
        }

        if (this.userRepository.existsByUserName(dto.getUserName())) {
            throw new IllegalArgumentException("This userName is exists, Try again!");
        }
        if (this.userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("This email is exists, Try again!");
        }

        if (dto.getRolesIDs() == null) {
            throw new IllegalArgumentException("At least one role is required");
        }

        List<Long> roleIds = dto.getRolesIDs()
                .stream()
                .distinct()
                .toList();

        List<Role> roles = roleRepository.findAllById(roleIds);
        if (roles.size() != dto.getRolesIDs().size()) {
            throw new IllegalArgumentException("One or more Role IDs are invalid");
        }

        AppUser user = new AppUser();
        user.setEmail(dto.getEmail());
        user.setEnabled(true);
        user.setUserName(dto.getUserName());
        user.setFullName(dto.getFullName());
        user.setPassword(this.passwordEncoder.encode(dto.getPassword()));
        user.setAccounts(new ArrayList<>());
        user.setUser_roles(new ArrayList<>());

        AppUser savedUser = this.userRepository.save(user);

        List<User_Roles> userRoles = roles
                .stream()
                .map(role -> new User_Roles(
                        null, savedUser, role))
                .toList();

        this.userRolesRepository.saveAll(userRoles);

        savedUser.setUser_roles(userRoles);

        this.accountService.createAccountForUser(savedUser,
                dto.getCurrency(), dto.getBalance());

        return toRespnseDto(savedUser);
    }

    public UserResponseDto updateUser(Long id, UserRequestDto dto) {

        AppUser user = this.userRepository.findById(id)
                .orElseThrow(() -> {
                    throw new IllegalArgumentException("User not found");
                });

        if (userRepository.existsByUserNameAndIdNot(dto.getUserName(), id)) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.setEmail(dto.getEmail());
        user.setUserName(dto.getUserName());
        user.setFullName(dto.getFullName());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        AppUser savedUser = this.userRepository.save(user);

        return toRespnseDto(savedUser);
    }

    public String deleteById(Long id) {
        AppUser user = this.userRepository.findById(id)
                .orElseThrow(() -> {
                    throw new IllegalArgumentException("User not found exception");
                });

        this.accountRepository.deleteAll(user.getAccounts());

        this.userRolesRepository.deleteAll(user.getUser_roles());

        this.userRepository.delete(user);

        return "User deleted successfully";
    }

    public String updateUserRoles(Long userId, UpdateRolesRequestDto dto, String ipAddress) {

        AppUser user = this.userRepository.findById(userId)
                .orElseThrow(() -> {
                    throw new IllegalArgumentException("User not found");
                });

        if (dto.getRolesIDs() == null || dto.getRolesIDs().size() == 0) {
            throw new IllegalArgumentException("At least one role is required");
        }

        List<String> oldRols = user.getUser_roles()
                .stream()
                .map(role -> role.getRoles().getName())
                .sorted()
                .toList();

        List<Long> roleIds = dto.getRolesIDs()
                .stream()
                .distinct()
                .toList();

        List<Role> roles = roleRepository.findAllById(roleIds);
        if (roles.size() != roleIds.size()) {
            throw new IllegalArgumentException("One or more Role IDs are invalid");
        }

        List<String> newRols = roles
                .stream()
                .map(role -> role.getName())
                .sorted()
                .toList();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String performedBy = authentication.getName();

        this.userRolesRepository.deleteAll(user.getUser_roles());

        List<User_Roles> newUserRoles = roles
                .stream()
                .map(role -> new User_Roles(
                        null, user, role))
                .toList();

        this.userRolesRepository.saveAll(newUserRoles);

        user.getUser_roles().clear();
        user.getUser_roles().addAll(newUserRoles);

        auditLogService.logRoleChange(
                performedBy,
                user.getId(),
                user.getUserName(),
                String.join(", ", oldRols),
                String.join(", ", newRols),
                ipAddress,
                "Role Changed");

        return "User roles changed successfully";
    }

    private UserResponseDto toRespnseDto(AppUser user) {

        UserResponseDto response = new UserResponseDto();

        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setUsername(user.getUserName());
        response.setFullname(user.getFullName());
        response.setEnabled(user.isEnabled());
        response.setCreatedAt(user.getCreatedAt());
        response.setRoles(
                user.getUser_roles()
                        .stream()
                        .map(userRole -> userRole.getRoles().getName())
                        .toList());

        return response;
    }
}