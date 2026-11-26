package com.smartbank.service;


import com.smartbank.dto.AccountRequest;
import com.smartbank.dto.TransferResponse;
import com.smartbank.entity.Account;
import com.smartbank.exception.AccountNotFoundException;
import com.smartbank.exception.InsufficientBalanceException;
import com.smartbank.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;import com.smartbank.entity.BankTransaction;
import com.smartbank.repository.TransactionRepository;
import com.smartbank.dto.TransactionResponse;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import com.smartbank.dto.TransferRequest;
import java.util.Objects;

import javax.security.auth.login.AccountException;
import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public  Account createAccount(AccountRequest request){

        Account account = new Account();

        account.setAccountNumber(request.getAccountNumber());
        account.setAccountHolderName(request.getAccountHolderName());
        account.setAccountType(request.getAccountType());

        account.setBalance(BigDecimal.ZERO);
        account.setStatus("ACTIVE");

        return accountRepository.save(account);
    }

    public List<Account> getAllAccounts(){
        return accountRepository.findAll();
    }

    public Account getAccountById(Long id){
        return accountRepository.findById(id)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not fount with ID:" + id));

    }

    @Transactional
    public Account deposite(Long accountId, BigDecimal amount){
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Deposite amount must be grater than zero");
        }

        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not fount with ID:" + accountId));
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot deposit into a blocked account"
            );
        }

        account.setBalance(account.getBalance().add(amount));
        Account savedAccount = accountRepository.save(account);
        saveTransaction(savedAccount, "Deposit", amount);
        return savedAccount;
    }

    @Transactional
    public Account withdraw(Long accountId, BigDecimal amount){

        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Withdraw amount must be grater than zero");
        }

        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not fount with ID:" + accountId));

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot withdraw from a blocked account"
            );
        }

        if(account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        Account savedAccount = accountRepository.save(account);
        saveTransaction(savedAccount, "WITHDRAWAL", amount);
        return savedAccount;
    }


    public List<TransactionResponse> getTransactionHistory(Long accountId) {

        // Check whether the account exists
        getAccountById(accountId);

        List<BankTransaction> transactions =
                transactionRepository
                        .findByAccount_IdOrderByCreatedAtDesc(accountId);

        return transactions.stream()
                .map(transaction -> new TransactionResponse(
                        transaction.getId(),
                        transaction.getAccount().getId(),
                        transaction.getTransactionType(),
                        transaction.getAmount(),
                        transaction.getBalanceAfter(),
                        transaction.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }


    private void saveTransaction(Account account, String type, BigDecimal amount){
        BankTransaction transaction = new BankTransaction();

        transaction.setAccount(account);
        transaction.setTransactionType(type);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(account.getBalance());
        transaction.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(transaction);
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request){
        Long fromId = request.getFromAccountId();
        Long toId = request.getToAccountId();
        BigDecimal amount = request.getAmount();

        if(Objects.equals(fromId, toId)) {
            throw new IllegalArgumentException("Source and destination accounts must be differents");
        }

        //Lost accounts in id order to reduce deadlock risk
        Long firstId = Math.min(fromId, toId);
        Long secondId = Math.max(fromId, toId);

        Account first = accountRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new AccountNotFoundException("Account not fount with ID:" + firstId));

        Account second = accountRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found: " + secondId
                ));


        Account fromAccount = fromId.equals(firstId) ? first : second;
        Account toAccount = toId.equals(firstId) ? first : second;

        if(!"ACTIVE".equals(fromAccount.getStatus()) || !"ACTIVE".equals(toAccount.getStatus())) {
            throw new IllegalArgumentException("Both accounts must be ACTIVE");
        }

        if(fromAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        saveTransaction(fromAccount, "TRANSFER_OUT", amount);
        saveTransaction(toAccount, "TRANSFER_IN", amount);

        return new TransferResponse(
                "Money transferred successfully.",
                fromAccount.getId(),
                toAccount.getId(),
                amount,
                fromAccount.getBalance(),
                toAccount.getBalance()
        );

    }


    @Transactional
    public Account updateAccountStatus(
            Long accountId,
            String status) {

        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found: " + accountId
                        )
                );

        account.setStatus(status);

        return accountRepository.save(account);
    }


}
