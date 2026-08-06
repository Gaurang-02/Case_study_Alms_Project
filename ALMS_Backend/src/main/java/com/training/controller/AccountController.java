package com.training.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.training.model.Account;
import com.training.config.SessionEmployee;
import com.training.repository.AccountRepository;
import com.training.exception.DuplicateResourceException;
import com.training.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountRepository accountRepository;
    private final SessionEmployee employee;

    public AccountController(AccountRepository accountRepository, SessionEmployee employee) {
        this.accountRepository = accountRepository;
        this.employee = employee;
    }

    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        return ResponseEntity.ok(accountRepository.findAll());
    }

    @GetMapping("/{accountNo}")
    public ResponseEntity<Account> getAccountByNo(@PathVariable long accountNo) {
        return accountRepository.findById(accountNo)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Account " + accountNo + " was not found."));
    }

    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody Account account, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        if (accountRepository.existsById(account.getAccountNo())) {
            throw new DuplicateResourceException("Account " + account.getAccountNo() + " already exists.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(accountRepository.save(account));
    }

    @PutMapping("/{accountNo}")
    public ResponseEntity<Account> updateAccount(@PathVariable long accountNo, @RequestBody Account account, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        if (!accountRepository.existsById(accountNo)) {
            throw new ResourceNotFoundException("Account " + accountNo + " was not found.");
        }
        account.setAccountNo(accountNo);
        return ResponseEntity.ok(accountRepository.save(account));
    }

    @DeleteMapping("/{accountNo}")
    public ResponseEntity<Void> deleteAccount(@PathVariable long accountNo, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        if (!accountRepository.existsById(accountNo)) {
            throw new ResourceNotFoundException("Account " + accountNo + " was not found.");
        }
        accountRepository.deleteById(accountNo);
        return ResponseEntity.noContent().build();
    }
}
