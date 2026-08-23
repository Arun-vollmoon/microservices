package com.example.accountservice.controller;

import com.example.accountservice.entity.AccountEntity;
import com.example.accountservice.service.AccountService;
import com.example.accountservice.dto.AmountRequest;
import com.example.accountservice.dto.TransferRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {
    @Autowired
    private AccountService accountService;

    @PostMapping
    public AccountEntity createAccount(@RequestBody AccountEntity account) {
        return accountService.createAccount(account);
    }

    @GetMapping
    public List<AccountEntity> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/{accountId}")
    public AccountEntity getAccountById(@PathVariable Long accountId) {
        return accountService.getAccountById(accountId);
    }

    @PutMapping("/{accountId}")
    public AccountEntity updateAccount(@PathVariable Long accountId, @RequestBody AccountEntity account) {
        return accountService.updateAccount(accountId, account);
    }

    @DeleteMapping("/{accountId}")
    public String deleteAccount(@PathVariable Long accountId) {
        accountService.deleteAccount(accountId);
        return "deleted successfully";
    }

    @PostMapping("/{accountId}/deposit")
    public AccountEntity deposit(@PathVariable Long accountId, @RequestBody AmountRequest request) {
        return accountService.deposit(accountId, request.getAmount());
    }

    @PostMapping("/{accountId}/withdraw")
    public AccountEntity withdraw(@PathVariable Long accountId, @RequestBody AmountRequest request) {
        return accountService.withdraw(accountId, request.getAmount());
    }

    @GetMapping("/{accountId}/balance")
    public Double balance(@PathVariable Long accountId) { return accountService.getAccountById(accountId).getBalance(); }

    @PostMapping("/transfers")
    public String transfer(@RequestBody TransferRequest request) {
        accountService.transfer(request);
        return "Transfer completed";
    }

}
