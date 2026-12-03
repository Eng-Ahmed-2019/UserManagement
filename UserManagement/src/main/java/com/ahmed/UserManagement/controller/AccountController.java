package com.ahmed.UserManagement.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import com.ahmed.UserManagement.dto.AccountRequestDTO;
import com.ahmed.UserManagement.dto.AccountResponseDTO;
import com.ahmed.UserManagement.services.AccountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/createAccount")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AccountResponseDTO> createAccount(
            @Valid @RequestBody AccountRequestDTO dto) {

        AccountResponseDTO response = accountService.createAccount(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/get-MyAccounts")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AccountResponseDTO>> getMyAccounts() {

        List<AccountResponseDTO> response = accountService.getMyAccounts();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/getAllAccounts")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Page<AccountResponseDTO>> getAllAccounts(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {

        Page<AccountResponseDTO> response = accountService.getAllAccounts(pageable);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}