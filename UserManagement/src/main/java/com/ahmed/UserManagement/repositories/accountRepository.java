package com.ahmed.UserManagement.repositories;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.ahmed.UserManagement.entities.Account;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.jpa.repository.JpaRepository;

public interface accountRepository extends JpaRepository<Account, Long> {

    boolean existsByAccountNumber(String accountNumber);

    boolean existsByUserIdAndCurrency(Long userId, String currency);

    List<Account> findAllByUserId(Long userId);

    Page<Account> findAll(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT a FROM Account WHERE a.id = :accountId
            """)
    Optional<Account> findByIdForUpdate(
            @Param("accountId") Long accountId);
}