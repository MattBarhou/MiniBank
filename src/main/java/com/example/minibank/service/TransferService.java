package com.example.minibank.service;

import com.example.minibank.domain.entity.Account;
import com.example.minibank.domain.entity.BankTransaction;
import com.example.minibank.domain.enums.AccountStatus;
import com.example.minibank.domain.enums.TransactionStatus;
import com.example.minibank.domain.enums.TransactionType;
import com.example.minibank.repository.AccountRepository;
import com.example.minibank.repository.TransactionRepository;
import com.example.minibank.web.dto.TransferDtos;
import com.example.minibank.web.exception.BadRequestException;
import com.example.minibank.web.exception.ForbiddenException;
import com.example.minibank.web.exception.NotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class TransferService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final FraudService fraudService;

    public TransferService(AccountRepository accountRepository, TransactionRepository transactionRepository, FraudService fraudService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.fraudService = fraudService;
    }

    @Transactional
    public TransferDtos.TransferResponse transfer(String username, TransferDtos.TransferRequest request) {
        if (request.sourceAccountId().equals(request.destinationAccountId())) {
            throw new BadRequestException("Source and destination accounts must be different");
        }
        BigDecimal normalizedAmount = request.amount().setScale(2, RoundingMode.HALF_UP);
        Account source = accountRepository.findById(request.sourceAccountId()).orElseThrow(() -> new NotFoundException("Source account not found"));
        Account destination = accountRepository.findById(request.destinationAccountId()).orElseThrow(() -> new NotFoundException("Destination account not found"));

        if (!source.getOwner().getUsername().equals(username)) {
            throw new ForbiddenException("Cannot transfer from another user's account");
        }
        validateAccountForTransfer(source, "source");
        validateAccountForTransfer(destination, "destination");
        if (source.getBalance().compareTo(normalizedAmount) < 0) {
            throw new BadRequestException("Insufficient funds");
        }

        source.setBalance(source.getBalance().subtract(normalizedAmount));
        destination.setBalance(destination.getBalance().add(normalizedAmount));

        BankTransaction transaction = new BankTransaction();
        transaction.setSourceAccount(source);
        transaction.setDestinationAccount(destination);
        transaction.setAmount(normalizedAmount);
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setDescription(request.description());

        accountRepository.save(source);
        accountRepository.save(destination);
        BankTransaction saved = transactionRepository.save(transaction);
        fraudService.evaluateAndFlag(saved);
        return new TransferDtos.TransferResponse(saved.getId(), saved.getStatus().name());
    }

    private void validateAccountForTransfer(Account account, String role) {
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new BadRequestException("Cannot transfer with " + role + " account in CLOSED status");
        }
        if (account.getStatus() == AccountStatus.FROZEN) {
            throw new BadRequestException("Cannot transfer with " + role + " account in FROZEN status");
        }
    }
}
