package com.example.minibank.service;

import com.example.minibank.domain.entity.BankTransaction;
import com.example.minibank.domain.enums.TransactionType;
import com.example.minibank.repository.TransactionRepository;
import com.example.minibank.repository.UserRepository;
import com.example.minibank.repository.spec.TransactionSpecifications;
import com.example.minibank.web.dto.TransactionDtos;
import com.example.minibank.web.exception.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final UserRepository userRepository;

    public TransactionService(TransactionRepository transactionRepository, AccountService accountService, UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
        this.userRepository = userRepository;
    }

    public Page<TransactionDtos.TransactionResponse> listMyAccountTransactions(
        String username,
        Long accountId,
        Instant from,
        Instant to,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        TransactionType type,
        Pageable pageable
    ) {
        userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("User not found"));
        accountService.findAccountAuthorized(accountId, username);

        Specification<BankTransaction> spec = Specification.where(TransactionSpecifications.accountInvolved(accountId))
            .and(TransactionSpecifications.createdAfter(from))
            .and(TransactionSpecifications.createdBefore(to))
            .and(TransactionSpecifications.amountGte(minAmount))
            .and(TransactionSpecifications.amountLte(maxAmount))
            .and(TransactionSpecifications.byType(type));

        return transactionRepository.findAll(spec, pageable).map(tx -> new TransactionDtos.TransactionResponse(
            tx.getId(),
            tx.getSourceAccount() == null ? null : tx.getSourceAccount().getId(),
            tx.getDestinationAccount() == null ? null : tx.getDestinationAccount().getId(),
            tx.getAmount(),
            tx.getTransactionType(),
            tx.getStatus(),
            tx.getDescription(),
            tx.getCreatedAt()
        ));
    }
}
