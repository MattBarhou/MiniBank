package com.example.minibank.web.dto;

import com.example.minibank.domain.enums.TransactionStatus;
import com.example.minibank.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public class TransactionDtos {
    public record TransactionResponse(
        Long id,
        Long sourceAccountId,
        Long destinationAccountId,
        BigDecimal amount,
        TransactionType transactionType,
        TransactionStatus status,
        String description,
        Instant createdAt
    ) {}
}
