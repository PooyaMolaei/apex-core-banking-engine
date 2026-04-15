package com.bank.project.repository.transaction;

import com.bank.project.model.transaction.Transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    @Query("SELECT t FROM Transaction t " +
            "LEFT JOIN t.fromAccount f " +
            "LEFT JOIN t.toAccount a " +
            "WHERE f.accountNumber = :accountNumber OR a.accountNumber = :accountNumber " +
            "ORDER BY t.createdAt DESC")
    Page<Transaction> findTransactionHistory(@Param("accountNumber") String accountNumber, Pageable pageable);
}
