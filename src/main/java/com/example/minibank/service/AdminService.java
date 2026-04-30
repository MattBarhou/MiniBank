package com.example.minibank.service;

import com.example.minibank.repository.AccountRepository;
import com.example.minibank.repository.FraudFlagRepository;
import com.example.minibank.repository.UserRepository;
import com.example.minibank.web.dto.AccountDtos;
import com.example.minibank.web.dto.FraudDtos;
import com.example.minibank.web.exception.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final FraudFlagRepository fraudFlagRepository;
    private final AccountService accountService;
    private final AuditService auditService;

    public AdminService(UserRepository userRepository, AccountRepository accountRepository, FraudFlagRepository fraudFlagRepository, AccountService accountService, AuditService auditService) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.fraudFlagRepository = fraudFlagRepository;
        this.accountService = accountService;
        this.auditService = auditService;
    }

    public long totalUsers() {
        return userRepository.count();
    }

    public long totalAccounts() {
        return accountRepository.count();
    }

    public List<FraudDtos.FraudFlagResponse> listUnreviewedFraudFlags() {
        return fraudFlagRepository.findByReviewedFalseOrderByCreatedAtDesc().stream()
            .map(flag -> new FraudDtos.FraudFlagResponse(
                flag.getId(),
                flag.getTransaction().getId(),
                flag.getFlagType(),
                flag.getReason(),
                flag.isReviewed(),
                flag.getCreatedAt()
            ))
            .toList();
    }

    public AccountDtos.AccountResponse freezeAccount(Long accountId, String adminUsername) {
        var admin = userRepository.findByUsername(adminUsername).orElseThrow(() -> new NotFoundException("Admin user not found"));
        var account = accountService.freezeAccount(accountId);
        auditService.log(admin, "FREEZE_ACCOUNT", "ACCOUNT", accountId.toString(), "Account frozen by admin");
        return account;
    }
}
