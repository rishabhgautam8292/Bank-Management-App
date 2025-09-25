package com.bank.bankapp.service;

import java.util.List;

import com.bank.bankapp.entity.AccountEntity;
import com.bank.bankapp.entity.TransactionEntity;

public interface AccountService {

    /**
     * Account Operations
    */
    public String createAccount(AccountEntity account);
    public AccountEntity getAccountDetailsByAccountNumber(Long accountNumber);
    public List<AccountEntity> getAllAccountDetails();
    public AccountEntity depositAmount(Long accountNumber, Double amount);
    public AccountEntity withdrawAmount(Long accountNumber, Double amount);
    public String closeAccount(Long accountNumber);
    public String transferMoney(Long senderAccountNumber, Long recipientAccountNumber, Double amount);

    /**
     * Transaction History
    */
    public List<TransactionEntity> getTransactionHistory(Long accountNumber);
}
