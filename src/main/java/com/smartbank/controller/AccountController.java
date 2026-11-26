package com.smartbank.controller;


import com.smartbank.dto.*;
import com.smartbank.entity.Account;
import com.smartbank.entity.BankTransaction;
import com.smartbank.repository.AccountRepository;
import com.smartbank.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    @Autowired
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Account createAccount(@Valid @RequestBody AccountRequest request) {
        return accountService.createAccount(request);
    }

    @GetMapping
    public List<Account> findAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/id")
    public Account getAccountById(@PathVariable Long id) {
        return accountService.getAccountById(id);
    }

    @PostMapping("/{id}/deposite")
    public Account deposit(@PathVariable Long id,
                           @Valid @RequestBody DepositRequest request) {
        return accountService.deposite(id, request.getAmount());
    }

    @PostMapping("{id}/withdraw")
    public Account withdraw(@PathVariable Long id,
                            @Valid @RequestBody DepositRequest request) {
        return accountService.withdraw(id, request.getAmount());
    }

    @GetMapping("/{id}/transactions")
    public List<TransactionResponse> getTransactionHistory(@PathVariable Long id) {

        return accountService.getTransactionHistory(id);
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest request) {

        TransferResponse response = accountService.transfer(request);
        return ResponseEntity.ok(response);
    }


    @PatchMapping("/{id}/status")
    public ResponseEntity<Account> updateAccountStatus(
            @PathVariable Long id,
            @Valid @RequestBody AccountStatusRequest request) {

        Account account = accountService.updateAccountStatus(
                id,
                request.getStatus()
        );

        return ResponseEntity.ok(account);
    }



}
