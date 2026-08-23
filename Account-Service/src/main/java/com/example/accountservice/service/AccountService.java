package com.example.accountservice.service;

import java.util.List;
import java.util.UUID;

import com.example.accountservice.dto.TransferRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.accountservice.entity.AccountEntity;
import com.example.accountservice.repository.AccountRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    @Autowired
    private AccountRepository accountRepository;

    public AccountEntity createAccount(AccountEntity account) {
        if (account.getAccountNumber() == null || account.getAccountNumber().isBlank()) {
            account.setAccountNumber("ACC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        }
        if (account.getBalance() == null) account.setBalance(0.0);
        if (account.getBalance() < 0) throw new IllegalArgumentException("opening balance cannot be negative");
        return accountRepository.save(account);
    }
    public List<AccountEntity> getAllAccounts() {
        return accountRepository.findAll();
    }
    public AccountEntity getAccountById(Long accountId) {
        return accountRepository.findById(accountId).orElseThrow(() -> new IllegalArgumentException("account not found"));
    }
    public AccountEntity updateAccount(Long accountId, AccountEntity account) {
        AccountEntity existingAccount = getAccountById(accountId);
        return accountRepository.save(existingAccount);
    }
    public void deleteAccount(Long accountId) {
        accountRepository.deleteById(accountId);
    }
    @Transactional
    public AccountEntity deposit(Long accountId, Double amount) {
        validateAmount(amount);
        AccountEntity account = lockedAccount(accountId);
        account.setBalance(account.getBalance() + amount);
        return accountRepository.save(account);
    }
    @Transactional
    public AccountEntity withdraw(Long accountId, Double amount) {
        validateAmount(amount);
        AccountEntity account = lockedAccount(accountId);
        if (account.getBalance() < amount) throw new IllegalArgumentException("insufficient balance");
        account.setBalance(account.getBalance() - amount);
        return accountRepository.save(account);
    }
    @Transactional
    public String transfer(TransferRequest request) {

        Long senderid = request.getSourceAccountId();
        Long receiverid = request.getDestinationAccountId();
        Double amount = request.getAmount();
        validateAmount(amount);
        if (senderid == null || receiverid == null) {
            return "sender id and receiver id's  are required";
        }
        if (senderid.equals(receiverid)) {
            return "sender id and receiver id's must be different";
        }
        Long first = Math.min(senderid, receiverid);
        Long second = Math.max(senderid, receiverid);

        AccountEntity firstAccount = lockedAccount(first);
        AccountEntity secondAccount = lockedAccount(second);

        AccountEntity source =senderid.equals(first) ? firstAccount : secondAccount;

        AccountEntity destination =senderid.equals(first) ? secondAccount : firstAccount;

        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        if (!isAdmin(authentication)) {
            Long loggedInUserId = Long.valueOf(authentication.getDetails().toString());
            if (!loggedInUserId.equals(source.getUserId())) {
                throw new AccessDeniedException(
                        "you are not allowed to transfer from this account"
                );
            }
        }
        if (source.getBalance() < amount) {
            return "Insufficient balance";
        }
        source.setBalance(source.getBalance() - amount);

        destination.setBalance(destination.getBalance() + amount);
        accountRepository.save(source);
        accountRepository.save(destination);
        return "successfully transferred " + amount +" from account " + senderid +" to account " + receiverid;
    }
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }
    private AccountEntity lockedAccount(Long id) { return accountRepository.findWithLockByAccountId(id).orElseThrow(() -> new IllegalArgumentException("account not found")); }
    private void validateAmount(Double amount) { if (amount == null || amount <= 0 || !Double.isFinite(amount)) throw new IllegalArgumentException("amount must be a finite number greater than zero"); }
}
