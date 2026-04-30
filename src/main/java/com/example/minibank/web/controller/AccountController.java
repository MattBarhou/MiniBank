package com.example.minibank.web.controller;

import com.example.minibank.service.AccountService;
import com.example.minibank.web.dto.AccountDtos;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public AccountDtos.AccountResponse createAccount(@Valid @RequestBody AccountDtos.CreateAccountRequest request, Authentication authentication) {
        return accountService.createAccount(authentication.getName(), request);
    }

    @GetMapping
    public List<AccountDtos.AccountResponse> myAccounts(Authentication authentication) {
        return accountService.myAccounts(authentication.getName());
    }

    @GetMapping("/{accountId}")
    public AccountDtos.AccountResponse getAccount(@PathVariable Long accountId, Authentication authentication) {
        return accountService.getMyAccount(accountId, authentication.getName());
    }
}
