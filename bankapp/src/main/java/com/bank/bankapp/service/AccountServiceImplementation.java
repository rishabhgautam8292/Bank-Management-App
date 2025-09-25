package com.bank.bankapp.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bank.bankapp.entity.AccountEntity;
import com.bank.bankapp.entity.TransactionEntity;
import com.bank.bankapp.repository.AccountRepository;
import com.bank.bankapp.repository.TransactionRepository;

@Service // This is a service layer, that's why adding service annotation. This layer is handling exceptions also
public class AccountServiceImplementation implements AccountService {

    @Autowired
    AccountRepository repo;

    @Autowired
    TransactionRepository transactionRepo;

    @Override
    public String createAccount(AccountEntity account) {
        long accountNumberGenerated = generateAccountNumber();
        account.setAccountNumber(accountNumberGenerated);
        account.setAccountBalance(account.getAccountBalance() == null ? 0.0 : account.getAccountBalance()); // Validate account balance
        AccountEntity accountCreated = repo.save(account); // creates the account
        return "Account created successfully! Account Number: " + accountCreated.getAccountNumber();
    }

    private long generateAccountNumber() {
        SecureRandom random = new SecureRandom(); // generate random number
        Long generatedAccountNumber = 10000000L + random.nextInt(90000000); // generate 8 digit no.
        return generatedAccountNumber;
    }

    @Override
    public AccountEntity getAccountDetailsByAccountNumber(Long accountNumber) {
        return repo.findById(accountNumber)
                   .orElseThrow(() -> new RuntimeException("Account with account number " + accountNumber + " does not exist."));
    }

    @Override
    public List<AccountEntity> getAllAccountDetails() {
        List<AccountEntity> allAccountDetails = repo.findAll();
        if (allAccountDetails.isEmpty()) {
            throw new RuntimeException("No account details found");
        }
        return allAccountDetails; 
    }

    @Override
    public AccountEntity depositAmount(Long accountNumber, Double amountAdded) {
        Optional<AccountEntity> accountSelected = repo.findById(accountNumber);
        if (accountSelected.isEmpty()) {
            throw new RuntimeException("Account with account number " + accountNumber + " does not exist");
        }
        AccountEntity account = accountSelected.get();
        account.setAccountBalance(account.getAccountBalance() + amountAdded);
        logTransaction(accountNumber, "Deposit", amountAdded, null);
        return repo.save(account);
    }

    @Override
    public AccountEntity withdrawAmount(Long accountNumber, Double amountWithdrawn) {
        Optional<AccountEntity> accountSelected = repo.findById(accountNumber);
        if (accountSelected.isEmpty()) {
            throw new RuntimeException("Account with account number " + accountNumber + " does not exist");
        }
        AccountEntity account = accountSelected.get();
        Double currentAccountBalance = account.getAccountBalance();
        if (amountWithdrawn > currentAccountBalance) {
            throw new RuntimeException("Withdrawl unsuccessful. Account balance: " + currentAccountBalance);
        }
        account.setAccountBalance(account.getAccountBalance() - amountWithdrawn);
        logTransaction(accountNumber, "Withdrawl", amountWithdrawn, null);
        return repo.save(account);
    }

    @Override
    public String closeAccount(Long accountNumber) {
        Optional<AccountEntity> accountSelected = repo.findById(accountNumber);
        if (accountSelected.isEmpty()) {
            throw new RuntimeException("Account with account number " + accountNumber + " does not exist");
        }
        AccountEntity accountToClose = accountSelected.get();
        Double currentAccountBalance = accountToClose.getAccountBalance();
        if(currentAccountBalance > 0) {
            throw new RuntimeException("Account cannot be closed. Please withdraw the remaining balance. " + currentAccountBalance);
        }
        repo.deleteById(accountNumber); // deletes the account
        return "Account with account number " + accountNumber + " is closed successfully";
    }

    @Override
    public String transferMoney(Long fromAccountNumber, Long toAccountNumber, Double amount) {
        
        AccountEntity sender = repo.findById(fromAccountNumber)
                                   .orElseThrow(() -> new RuntimeException("Sender account with account number " + fromAccountNumber + "does not exist."));
        AccountEntity recipient = repo.findById(toAccountNumber)
                                     .orElseThrow(() -> new RuntimeException("Recipient account with account number " + toAccountNumber + " does not exist."));
        
        if (sender.getAccountBalance() < amount) {
            throw new RuntimeException("Insufficient balance in " + sender.getAccountHolderName() + "'s account. Current balance: " + sender.getAccountBalance());
        }

        sender.setAccountBalance(sender.getAccountBalance() - amount);
        recipient.setAccountBalance(recipient.getAccountBalance() + amount);

        repo.save(sender);
        repo.save(recipient);

        logTransaction(fromAccountNumber, "Transfer", amount, toAccountNumber);
        logTransaction(fromAccountNumber, "Transfer (Received)", amount, toAccountNumber);

        return "Transfer successful! " + amount + " has been transferred from " 
                + sender.getAccountHolderName() + "'s account (" + fromAccountNumber + ") to " 
                + recipient.getAccountHolderName() + "'s account (" + toAccountNumber + ").";
    }

    public void logTransaction(Long TransactionAccountNumber, String type, Double amount, Long targetaccountNumber) {
        TransactionEntity transaction = new TransactionEntity();
        transaction.setTransactionAccountNumber(TransactionAccountNumber);
        transaction.setTransactionType(type);
        transaction.setTransactionAmount(amount);;
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setTargetAccountNumber(targetaccountNumber);;
        transactionRepo.save(transaction);
    }

    @Override
    public List<TransactionEntity> getTransactionHistory(Long accountNumber) {
        List<TransactionEntity> transactions = transactionRepo.findByTransactionAccountNumber(accountNumber);
        if (transactions.isEmpty()) {
            throw new RuntimeException("No transactions found for account number: " + accountNumber);
        }
        return transactions;
    }

}
