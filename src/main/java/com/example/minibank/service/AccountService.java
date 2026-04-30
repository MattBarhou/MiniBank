package com.example.minibank.service;

import com.example.minibank.domain.entity.Account;
import com.example.minibank.domain.entity.UserEntity;
import com.example.minibank.domain.enums.AccountStatus;
import com.example.minibank.repository.AccountRepository;
import com.example.minibank.repository.UserRepository;
import com.example.minibank.web.dto.AccountDtos;
import com.example.minibank.web.exception.ForbiddenException;
import com.example.minibank.web.exception.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountService(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    public AccountDtos.AccountResponse createAccount(String username, AccountDtos.CreateAccountRequest request) {
        UserEntity owner = userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("User not found"));
        Account account = new Account();
        account.setOwner(owner);
        account.setAccountType(request.accountType());
        account.setStatus(AccountStatus.ACTIVE);
        account.setBalance(request.initialDeposit());
        account.setAccountNumber(generateAccountNumber());
        Account saved = accountRepository.save(account);
        return toResponse(saved);
    }

    public List<AccountDtos.AccountResponse> myAccounts(String username) {
        UserEntity user = userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("User not found"));
        return accountRepository.findByOwnerId(user.getId()).stream().map(this::toResponse).toList();
    }

    public Account findAccountAuthorized(Long id, String username) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new NotFoundException("Account not found"));
        if (!account.getOwner().getUsername().equals(username)) {
            throw new ForbiddenException("Account does not belong to authenticated user");
        }
        return account;
    }

    public AccountDtos.AccountResponse getMyAccount(Long id, String username) {
        return toResponse(findAccountAuthorized(id, username));
    }

    public AccountDtos.AccountResponse freezeAccount(Long id) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new NotFoundException("Account not found"));
        account.setStatus(AccountStatus.FROZEN);
        return toResponse(accountRepository.save(account));
    }

    AccountDtos.AccountResponse toResponse(Account account) {
        return new AccountDtos.AccountResponse(
            account.getId(),
            account.getAccountNumber(),
            account.getAccountType(),
            account.getStatus(),
            account.getBalance(),
            account.getCurrency()
        );
    }

    private String generateAccountNumber() {
        return "MB" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
    }
}
