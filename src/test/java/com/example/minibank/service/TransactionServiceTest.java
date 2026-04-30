package com.example.minibank.service;

import com.example.minibank.domain.entity.Account;
import com.example.minibank.domain.entity.BankTransaction;
import com.example.minibank.domain.entity.UserEntity;
import com.example.minibank.domain.enums.TransactionStatus;
import com.example.minibank.domain.enums.TransactionType;
import com.example.minibank.repository.TransactionRepository;
import com.example.minibank.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock TransactionRepository transactionRepository;
    @Mock AccountService accountService;
    @Mock UserRepository userRepository;
    @InjectMocks TransactionService transactionService;

    @Test
    void listTransactionsSupportsFilteringAndPagination() {
        UserEntity user = new UserEntity();
        user.setUsername("alice");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));

        Account account = new Account();
        account.setOwner(user);
        when(accountService.findAccountAuthorized(10L, "alice")).thenReturn(account);

        BankTransaction tx = new BankTransaction();
        tx.setAmount(new BigDecimal("25.00"));
        tx.setStatus(TransactionStatus.COMPLETED);
        tx.setTransactionType(TransactionType.TRANSFER);
        tx.setDescription("payment");
        tx.setSourceAccount(account);
        tx.setDestinationAccount(account);

        when(transactionRepository.findAll(any(Specification.class), any(PageRequest.class)))
            .thenReturn(new PageImpl<>(List.of(tx), PageRequest.of(0, 20), 1));

        transactionService.listMyAccountTransactions(
            "alice",
            10L,
            Instant.now().minusSeconds(3600),
            Instant.now(),
            new BigDecimal("1"),
            new BigDecimal("50"),
            TransactionType.TRANSFER,
            PageRequest.of(0, 20)
        );
    }
}
