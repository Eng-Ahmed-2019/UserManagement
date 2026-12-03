package com.ahmed.UserManagement.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Pageable;
import com.ahmed.UserManagement.dto.UserRequestDto;
import org.springframework.data.web.PageableDefault;
import com.ahmed.UserManagement.dto.UserResponseDto;
import com.ahmed.UserManagement.services.UserService;
import com.ahmed.UserManagement.dto.UpdateRolesRequestDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ahmed.UserManagement.repositories.accountRepository;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private UserService userService;

    public UserController(UserService userService, accountRepository accountRepository) {
        this.userService = userService;
    }

    @GetMapping("/getAllUsers")
    // @PreAuthorize("isAuthenticated()")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Page<UserResponseDto>> getAllUsers(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {

        Page<UserResponseDto> response = this.userService.getAllUsers(pageable);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/getUserById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<UserResponseDto> getById(@PathVariable Long id) {

        UserResponseDto response = this.userService.getUserById(id);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/createUser")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto dto) {

        UserResponseDto response = this.userService.createUser(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/updateUserData/{id}")
    public ResponseEntity<UserResponseDto> updateUserData(
            @PathVariable Long id, @Valid @RequestBody UserRequestDto dto) {
        UserResponseDto response = this.userService.updateUser(id, dto);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteById/{id}")
    public ResponseEntity<String> deleteById(@PathVariable Long id) {

        String response = this.userService.deleteById(id);

        return ResponseEntity.status(HttpStatus.OK).body(response);
        // return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/updateUserRoles/{userId}")
    public ResponseEntity<String> updateUserRoles(
            @PathVariable Long userId, @Valid @RequestBody UpdateRolesRequestDto dto,
            HttpServletRequest request) {

        String ip = request.getRemoteAddr();

        String response = this.userService.updateUserRoles(userId, dto, ip);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}