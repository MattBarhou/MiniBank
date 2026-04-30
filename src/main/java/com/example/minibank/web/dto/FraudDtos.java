package com.example.minibank.web.dto;

import com.example.minibank.domain.enums.FraudFlagType;

import java.time.Instant;

public class FraudDtos {
    public record FraudFlagResponse(
        Long id,
        Long transactionId,
        FraudFlagType flagType,
        String reason,
        boolean reviewed,
        Instant createdAt
    ) {}
}
