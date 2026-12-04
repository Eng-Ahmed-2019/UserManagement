package com.ahmed.UserManagement.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import com.ahmed.UserManagement.dto.TransferRequestDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.ahmed.UserManagement.dto.TransactionResponseDto;
import com.ahmed.UserManagement.services.TransactionService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/transactional")
public class TransactionalController {

    private final TransactionService transactionService;

    public TransactionalController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/getAllTransactions")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Page<TransactionResponseDto>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<TransactionResponseDto> transactions = transactionService.getAllTransactions(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(transactions);
    }

    @GetMapping("/getMyTransactions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<TransactionResponseDto>> getMyAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<TransactionResponseDto> transactions = transactionService.getMyTransactions(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(transactions);
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<String> transfer(
            @Valid @RequestBody TransferRequestDto dto) {
        String response = transactionService.transfer(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<String> approve(
            @PathVariable Long id) {
        String response = transactionService.approve(id);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/reject/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<String> reject(
            @PathVariable Long id) {
        String response = transactionService.reject(id);

        return ResponseEntity.ok(response);
    }
}