package com.example.minibank.repository;

import com.example.minibank.domain.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;

public interface TransactionRepository extends JpaRepository<BankTransaction, Long>, JpaSpecificationExecutor<BankTransaction> {
    long countBySourceAccountIdAndCreatedAtAfter(Long accountId, Instant createdAt);
}
