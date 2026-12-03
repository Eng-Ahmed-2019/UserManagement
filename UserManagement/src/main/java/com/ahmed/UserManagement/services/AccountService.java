package com.ahmed.UserManagement.services;

import java.util.List;
import java.math.BigDecimal;
import java.security.SecureRandom;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;
import com.ahmed.UserManagement.entities.Account;
import com.ahmed.UserManagement.entities.AppUser;
import com.ahmed.UserManagement.dto.AccountRequestDTO;
import com.ahmed.UserManagement.dto.AccountResponseDTO;
import com.ahmed.UserManagement.repositories.userRepository;
import com.ahmed.UserManagement.repositories.accountRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
@Transactional
public class AccountService {

    private final accountRepository accountRepository;
    private final userRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public AccountService(
            accountRepository accountRepository,
            userRepository userRepository) {

        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    public AccountResponseDTO createAccount(AccountRequestDTO dto) {

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        AppUser user = userRepository.findByUserName(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String currency = dto.getCurrency()
                .trim()
                .toUpperCase();

        if (accountRepository.existsByUserIdAndCurrency(
                user.getId(), currency)) {

            throw new IllegalArgumentException(
                    "You already have an account with this currency");
        }

        Account account = new Account();

        account.setAccountNumber(generateAccountNumber());
        account.setBalance(BigDecimal.ZERO);
        account.setCurrency(currency);
        account.setUser(user);

        Account savedAccount = accountRepository.save(account);

        return toResponseDTO(savedAccount);
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getMyAccounts() {

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        AppUser user = userRepository.findByUserName(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return accountRepository.findAllByUserId(user.getId())
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<AccountResponseDTO> getAllAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable)
                .map(this::toResponseDTO);
    }

    private String generateAccountNumber() {

        String accountNumber;

        do {
            accountNumber = generateRandomNumber();
        } while (accountRepository.existsByAccountNumber(accountNumber));

        return accountNumber;
    }

    private String generateRandomNumber() {

        StringBuilder number = new StringBuilder();

        for (int i = 0; i < 12; i++) {

            number.append(secureRandom.nextInt(10));
        }

        return number.toString();
    }

    private AccountResponseDTO toResponseDTO(Account account) {

        return new AccountResponseDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getCurrency());
    }
}