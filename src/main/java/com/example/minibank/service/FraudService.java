package com.example.minibank.service;

import com.example.minibank.domain.entity.BankTransaction;
import com.example.minibank.domain.entity.FraudFlag;
import com.example.minibank.domain.enums.FraudFlagType;
import com.example.minibank.repository.FraudFlagRepository;
import com.example.minibank.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class FraudService {
    private final FraudFlagRepository fraudFlagRepository;
    private final TransactionRepository transactionRepository;
    private final BigDecimal highTransferThreshold;
    private final int maxTransfersPerWindow;
    private final int transferWindowMinutes;

    public FraudService(
        FraudFlagRepository fraudFlagRepository,
        TransactionRepository transactionRepository,
        @Value("${app.fraud.high-transfer-threshold}") BigDecimal highTransferThreshold,
        @Value("${app.fraud.max-transfers-per-window}") int maxTransfersPerWindow,
        @Value("${app.fraud.transfer-window-minutes}") int transferWindowMinutes
    ) {
        this.fraudFlagRepository = fraudFlagRepository;
        this.transactionRepository = transactionRepository;
        this.highTransferThreshold = highTransferThreshold;
        this.maxTransfersPerWindow = maxTransfersPerWindow;
        this.transferWindowMinutes = transferWindowMinutes;
    }

    public void evaluateAndFlag(BankTransaction transaction) {
        List<FraudFlag> flags = new ArrayList<>();
        if (transaction.getAmount().compareTo(highTransferThreshold) >= 0) {
            flags.add(createFlag(transaction, FraudFlagType.HIGH_VALUE_TRANSFER, "Transfer amount exceeds high-value threshold"));
        }

        Instant windowStart = Instant.now().minus(transferWindowMinutes, ChronoUnit.MINUTES);
        long transferCount = transactionRepository.countBySourceAccountIdAndCreatedAtAfter(
            transaction.getSourceAccount().getId(),
            windowStart
        );
        if (transferCount >= maxTransfersPerWindow) {
            flags.add(createFlag(transaction, FraudFlagType.FREQUENT_TRANSFER, "High frequency of transfers detected"));
        }
        if (!flags.isEmpty()) {
            fraudFlagRepository.saveAll(flags);
        }
    }

    private FraudFlag createFlag(BankTransaction transaction, FraudFlagType type, String reason) {
        FraudFlag flag = new FraudFlag();
        flag.setTransaction(transaction);
        flag.setFlagType(type);
        flag.setReason(reason);
        return flag;
    }
}
