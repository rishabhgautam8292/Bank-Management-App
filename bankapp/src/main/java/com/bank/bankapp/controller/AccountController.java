package com.bank.bankapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.bank.bankapp.entity.AccountEntity;
import com.bank.bankapp.entity.TransactionEntity;
import com.bank.bankapp.service.AccountService;

@RestController
@RequestMapping("/account")
public class AccountController {

    @Autowired
    AccountService service;

    // CREATE account
    @PostMapping("/create")
    public ResponseEntity<String> addAccount(@RequestBody AccountEntity account) {
        String successMessage = service.createAccount(account); // calls service layer to handle account creation
        return ResponseEntity.status(HttpStatus.CREATED).body(successMessage);
    }

    // READ, get account details by account number
    @GetMapping("/accountnumber/{accountNumber}")
    public ResponseEntity<?> getAccountById(@PathVariable Long accountNumber) {
        try {
            AccountEntity account = service.getAccountDetailsByAccountNumber(accountNumber);
            return ResponseEntity.ok(account);
        } catch (Exception e) { // throw exception message which is at service layer
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        
    }

    @GetMapping("/getallaccounts")
    public ResponseEntity<?> getAllAccounts() {
        try {
            List<AccountEntity> allAccountDetails = service.getAllAccountDetails();
            return ResponseEntity.ok(allAccountDetails);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // UPDATE, add money in account
    @PutMapping("/deposit/{accountNumber}/{amount}")
    public ResponseEntity<String> addMoney(@PathVariable Long accountNumber, @PathVariable Double amount) {
        try {
            AccountEntity account = service.depositAmount(accountNumber, amount);
            return ResponseEntity.ok("Amount deposited successfully. Updated balance: " + account.getAccountBalance());
        } catch (RuntimeException e) { // handle case where account is not found
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // UPDATE, withdraw money from account
    @PutMapping("/withdraw/{accountNumber}/{amount}")
    public ResponseEntity<String> withdrawMoney(@PathVariable Long accountNumber, @PathVariable double amount) {
        try {
            AccountEntity account = service.withdrawAmount(accountNumber, amount);
            return ResponseEntity.ok("Amount withdrawn successfully. Updated balance: " + account.getAccountBalance());
        } catch (RuntimeException e) { // handle case where account is not found
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // DELETE, delete account
    @DeleteMapping("/detete/{accountNumber}")
    public ResponseEntity<String> deleteAccount(@PathVariable Long accountNumber) {
        try {
            String closureMessage = service.closeAccount(accountNumber);
            return ResponseEntity.ok(closureMessage);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // transfer money
    @PutMapping("/transfer/{fromAccountNumber}/{toAccountNumber}/{amount}")
    public ResponseEntity<String> transferMoney(@PathVariable Long fromAccountNumber, @PathVariable Long toAccountNumber, @PathVariable Double amount) {
        try {
            String transferMessage = service.transferMoney(fromAccountNumber, toAccountNumber, amount);
            return ResponseEntity.ok(transferMessage);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // READ, Transaction History
    @GetMapping("/transactions/{accountNumber}")
    public ResponseEntity<?> transactions(@PathVariable Long accountNumber) {
        try {
            List<TransactionEntity> transactions = service.getTransactionHistory(accountNumber);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    
}
