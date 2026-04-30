package com.example.minibank.web.controller;

import com.example.minibank.domain.enums.TransactionType;
import com.example.minibank.service.TransactionService;
import com.example.minibank.web.dto.TransactionDtos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public Page<TransactionDtos.TransactionResponse> listTransactions(
        Authentication authentication,
        @RequestParam Long accountId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
        @RequestParam(required = false) BigDecimal minAmount,
        @RequestParam(required = false) BigDecimal maxAmount,
        @RequestParam(required = false) TransactionType type,
        Pageable pageable
    ) {
        return transactionService.listMyAccountTransactions(
            authentication.getName(),
            accountId,
            from,
            to,
            minAmount,
            maxAmount,
            type,
            pageable
        );
    }
}
