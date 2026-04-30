package com.example.minibank.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class TransferDtos {
    public record TransferRequest(
        @NotNull Long sourceAccountId,
        @NotNull Long destinationAccountId,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @Size(max = 255) String description
    ) {}

    public record TransferResponse(
        Long transactionId,
        String status
    ) {}
}
