package com.example.minibank.repository.spec;

import com.example.minibank.domain.entity.BankTransaction;
import com.example.minibank.domain.enums.TransactionType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.Instant;

public final class TransactionSpecifications {
    private TransactionSpecifications() {}

    public static Specification<BankTransaction> accountInvolved(Long accountId) {
        return (root, query, cb) -> cb.or(
            cb.equal(root.get("sourceAccount").get("id"), accountId),
            cb.equal(root.get("destinationAccount").get("id"), accountId)
        );
    }

    public static Specification<BankTransaction> createdAfter(Instant from) {
        return (root, query, cb) -> from == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<BankTransaction> createdBefore(Instant to) {
        return (root, query, cb) -> to == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }

    public static Specification<BankTransaction> amountGte(BigDecimal minAmount) {
        return (root, query, cb) -> minAmount == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("amount"), minAmount);
    }

    public static Specification<BankTransaction> amountLte(BigDecimal maxAmount) {
        return (root, query, cb) -> maxAmount == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("amount"), maxAmount);
    }

    public static Specification<BankTransaction> byType(TransactionType type) {
        return (root, query, cb) -> type == null ? cb.conjunction() : cb.equal(root.get("transactionType"), type);
    }
}
