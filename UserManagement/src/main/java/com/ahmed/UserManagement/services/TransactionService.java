package com.ahmed.UserManagement.services;

import java.util.List;
import java.time.Instant;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;
import com.ahmed.UserManagement.entities.Account;
import com.ahmed.UserManagement.entities.AppUser;
import com.ahmed.UserManagement.enums.transStatus;
import com.ahmed.UserManagement.entities.Transaction;
import com.ahmed.UserManagement.dto.TransferRequestDto;
import com.ahmed.UserManagement.dto.TransactionResponseDto;
import com.ahmed.UserManagement.repositories.userRepository;
import com.ahmed.UserManagement.repositories.transRepository;
import org.springframework.web.server.ResponseStatusException;
import com.ahmed.UserManagement.repositories.accountRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
@Transactional
public class TransactionService {

        private final transRepository Transrepository;
        private final userRepository UserRepository;
        private final accountRepository AccountRepository;

        public TransactionService(transRepository Repository,
                        userRepository userRepository,
                        accountRepository AccountRepository) {
                this.Transrepository = Repository;
                this.UserRepository = userRepository;
                this.AccountRepository = AccountRepository;
        }

        @Transactional(readOnly = true)
        public Page<TransactionResponseDto> getAllTransactions(Pageable pageable) {
                return this.Transrepository.getAllTransactions(pageable).map(this::toResponseDto);
        }

        @Transactional(readOnly = true)
        public Page<TransactionResponseDto> getMyTransactions(Pageable pageable) {

                String username = SecurityContextHolder
                                .getContext()
                                .getAuthentication()
                                .getName();

                AppUser user = this.UserRepository.findByUserName(username)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                return this.Transrepository.getMyAllTransactions(user.getId(), pageable)
                                .map(this::toResponseDto);
        }

        public String transfer(
                        TransferRequestDto request) {

                String username = SecurityContextHolder
                                .getContext()
                                .getAuthentication()
                                .getName();

                AppUser user = UserRepository
                                .findByUserName(username)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "User not found"));

                Long sourceId = request.getSourceAccountId();
                Long destinationId = request.getDestinationAccountId();

                validateAccountIds(sourceId, destinationId);

                List<Long> accountIds = List.of(sourceId, destinationId)
                                .stream()
                                .sorted()
                                .toList();

                Account first = lockAccount(accountIds.get(0));
                Account second = lockAccount(accountIds.get(1));

                Account source = sourceId.equals(first.getId())
                                ? first
                                : second;

                Account destination = destinationId.equals(first.getId())
                                ? first
                                : second;

                if (!source.getCurrency().equals(destination.getCurrency())) {
                        throw new IllegalArgumentException("Currency doesn't match");
                }

                if (!source.getUser().getId().equals(user.getId())) {
                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "You do not own the source account");
                }

                validateTransfer(source, destination, request.getAmount());

                Transaction transaction = new Transaction();
                transaction.setAmount(request.getAmount());
                transaction.setSourceAccount(source);
                transaction.setDestinationAccount(destination);
                transaction.setStatus(transStatus.PENDING);
                transaction.setCreatedAt(Instant.now());

                Transrepository.save(transaction);

                return "Waiting for review transfer request";
        }

        public String approve(Long transactionId) {

                Transaction transaction = Transrepository
                                .findByIdForUpdate(transactionId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Transaction not found"));

                if (transaction.getStatus() != transStatus.PENDING) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Transaction is not pending");
                }

                Long sourceId = transaction.getSourceAccount().getId();
                Long destinationId = transaction.getDestinationAccount().getId();

                List<Long> accountIds = List.of(sourceId, destinationId)
                                .stream()
                                .sorted()
                                .toList();

                Account first = lockAccount(accountIds.get(0));
                Account second = lockAccount(accountIds.get(1));

                Account source = sourceId.equals(first.getId())
                                ? first
                                : second;

                Account destination = destinationId.equals(first.getId())
                                ? first
                                : second;

                BigDecimal amount = transaction.getAmount();

                if (source.getBalance().compareTo(amount) < 0) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Insufficient balance");
                }

                if (!source.getCurrency().equals(destination.getCurrency())) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Account currencies do not match");
                }

                source.setBalance(source.getBalance().subtract(amount));
                destination.setBalance(
                                destination.getBalance().add(amount));

                transaction.setStatus(transStatus.APPROVED);

                AccountRepository.save(source);
                AccountRepository.save(destination);

                Transrepository.save(transaction);

                return "Transaction approved Successfully";
        }

        public String reject(Long transactionId) {

                Transaction transaction = Transrepository
                                .findByIdForUpdate(transactionId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Transaction not found"));

                if (transaction.getStatus() != transStatus.PENDING) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Transaction is not pending");
                }

                transaction.setStatus(transStatus.REJECTED);

                Transrepository.save(transaction);

                return "Transaction rejected Successfully";
        }

        private Account lockAccount(Long accountId) {
                return this.AccountRepository.findByIdForUpdate(accountId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Account not found: " + accountId));
        }

        private void validateAccountIds(
                        Long sourceId,
                        Long destinationId) {

                if (sourceId.equals(destinationId)) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Source and destination accounts must be different");
                }
        }

        private void validateTransfer(Account source,
                        Account destination,
                        BigDecimal amount) {

                if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Amount must be greater than zero");
                }

                if (!source.getCurrency().equals(destination.getCurrency())) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Account currencies do not match");
                }

                if (source.getBalance().compareTo(amount) < 0) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Insufficient balance");
                }
        }

        private TransactionResponseDto toResponseDto(Transaction transaction) {

                return new TransactionResponseDto(
                                transaction.getId(),
                                transaction.getAmount(),
                                transaction.getSourceAccount().getId(),
                                transaction.getDestinationAccount().getId(),
                                transaction.getStatus().name(),
                                transaction.getCreatedAt());
        }
}