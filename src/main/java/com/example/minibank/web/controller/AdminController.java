package com.example.minibank.web.controller;

import com.example.minibank.service.AdminService;
import com.example.minibank.web.dto.AccountDtos;
import com.example.minibank.web.dto.FraudDtos;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public Map<String, Long> dashboard() {
        return Map.of(
            "totalUsers", adminService.totalUsers(),
            "totalAccounts", adminService.totalAccounts()
        );
    }

    @GetMapping("/fraud-flags")
    public List<FraudDtos.FraudFlagResponse> unreviewedFraudFlags() {
        return adminService.listUnreviewedFraudFlags();
    }

    @PatchMapping("/accounts/{accountId}/freeze")
    public AccountDtos.AccountResponse freezeAccount(@PathVariable Long accountId, Authentication authentication) {
        return adminService.freezeAccount(accountId, authentication.getName());
    }
}
