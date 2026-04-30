package com.example.minibank.service;

import com.example.minibank.domain.entity.Account;
import com.example.minibank.domain.entity.BankTransaction;
import com.example.minibank.domain.entity.UserEntity;
import com.example.minibank.domain.enums.AccountStatus;
import com.example.minibank.repository.AccountRepository;
import com.example.minibank.repository.TransactionRepository;
import com.example.minibank.web.dto.TransferDtos;
import com.example.minibank.web.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {
    @Mock AccountRepository accountRepository;
    @Mock TransactionRepository transactionRepository;
    @Mock FraudService fraudService;
    @InjectMocks TransferService transferService;

    @Test
    void transferFailsWhenInsufficientFunds() {
        UserEntity owner = new UserEntity();
        owner.setUsername("alice");

        Account source = new Account();
        source.setOwner(owner);
        source.setStatus(AccountStatus.ACTIVE);
        source.setBalance(new BigDecimal("10.00"));

        Account destination = new Account();
        destination.setOwner(owner);
        destination.setStatus(AccountStatus.ACTIVE);
        destination.setBalance(new BigDecimal("20.00"));

        when(accountRepository.findById(1L)).thenReturn(Optional.of(source));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(destination));

        assertThrows(BadRequestException.class, () -> transferService.transfer(
            "alice",
            new TransferDtos.TransferRequest(1L, 2L, new BigDecimal("50.00"), "test")
        ));
    }

    @Test
    void transferSucceedsForValidRequest() {
        UserEntity owner = new UserEntity();
        owner.setUsername("alice");

        Account source = new Account();
        source.setOwner(owner);
        source.setStatus(AccountStatus.ACTIVE);
        source.setBalance(new BigDecimal("100.00"));

        Account destination = new Account();
        destination.setOwner(owner);
        destination.setStatus(AccountStatus.ACTIVE);
        destination.setBalance(new BigDecimal("20.00"));

        BankTransaction tx = new BankTransaction();
        tx.setStatus(com.example.minibank.domain.enums.TransactionStatus.COMPLETED);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(source));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(destination));
        when(transactionRepository.save(ArgumentMatchers.any(BankTransaction.class))).thenReturn(tx);

        transferService.transfer("alice", new TransferDtos.TransferRequest(1L, 2L, new BigDecimal("5.00"), "ok"));
    }

    @Test
    void transferUsesRoundedAmountForBalancesAndTransaction() {
        UserEntity owner = new UserEntity();
        owner.setUsername("alice");

        Account source = new Account();
        source.setOwner(owner);
        source.setStatus(AccountStatus.ACTIVE);
        source.setBalance(new BigDecimal("100.00"));

        Account destination = new Account();
        destination.setOwner(owner);
        destination.setStatus(AccountStatus.ACTIVE);
        destination.setBalance(new BigDecimal("20.00"));

        BankTransaction tx = new BankTransaction();
        tx.setStatus(com.example.minibank.domain.enums.TransactionStatus.COMPLETED);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(source));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(destination));
        when(transactionRepository.save(ArgumentMatchers.any(BankTransaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        transferService.transfer("alice", new TransferDtos.TransferRequest(1L, 2L, new BigDecimal("10.005"), "rounded"));

        assertEquals(new BigDecimal("89.99"), source.getBalance());
        assertEquals(new BigDecimal("30.01"), destination.getBalance());
    }
}
