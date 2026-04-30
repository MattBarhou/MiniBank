package com.example.minibank.web.dto;

import com.example.minibank.domain.enums.AccountStatus;
import com.example.minibank.domain.enums.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class AccountDtos {
    public record CreateAccountRequest(
        @NotNull AccountType accountType,
        @NotNull @DecimalMin("0.00") BigDecimal initialDeposit
    ) {}

    public record AccountResponse(
        Long id,
        String accountNumber,
        AccountType accountType,
        AccountStatus status,
        BigDecimal balance,
        String currency
    ) {}
}
