package com.bank.bankapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@SuppressWarnings("unused")
@Entity
@Table
public class AccountEntity {

    @Id // makes accountNumber as a primary key
    // @GeneratedValue(strategy = GenerationType.IDENTITY) // id should be created via sql
    @Column (name = "account number", unique = true, nullable = false)
    private Long accountNumber;

    @Column (name = "Name") // column name will be as "Name" instead of accountHolderName
    private String accountHolderName;

    @Column (name = "Balance") 
    private Double accountBalance;

    // Default constructor (required by Hibernate)
    public AccountEntity() {}
    
    // Parameterized constructor
    public AccountEntity(String accountHolderName, Double accountBalance) {
        this.accountHolderName = accountHolderName;
        this.accountBalance = accountBalance != null ? accountBalance : 0.0;
    }

    // Getters and Setters
    public Long getAccountNumber() {
        return accountNumber;
    }
    public void setAccountNumber(Long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }
    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public Double getAccountBalance() {
        return accountBalance == null ? 0.0 : accountBalance;
    }
    public void setAccountBalance(Double accountBalance) {
        this.accountBalance = accountBalance;
    }

    @Override
    public String toString() {
        return "Account [accountNumber=" + accountNumber + ", accountHolderName=" + accountHolderName
                + ", accountBalance=" + accountBalance + "]";
    }
    
}
