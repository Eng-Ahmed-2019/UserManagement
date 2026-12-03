package com.ahmed.UserManagement.repositories;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import com.ahmed.UserManagement.entities.Transaction;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface transRepository extends JpaRepository<Transaction, Long> {

      @Query("SELECT t FROM Transaction t")
      Page<Transaction> getAllTransactions(Pageable pageable);

      @Query("""
                  SELECT t
                  FROM Transaction t
                  WHERE t.sourceAccount.user.id = :userId
                     OR t.destinationAccount.user.id = :userId
                  """)
      Page<Transaction> getMyAllTransactions(
                  @Param("userId") Long userId,
                  Pageable pageable);

      @Lock(LockModeType.PESSIMISTIC_WRITE)
      @Query("""
                  SELECT t
                  FROM Transaction t
                  WHERE t.id = :transactionId
                  """)
      Optional<Transaction> findByIdForUpdate(
                  @Param("transactionId") Long transactionId);
}