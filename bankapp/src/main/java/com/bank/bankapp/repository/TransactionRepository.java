package com.bank.bankapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.bankapp.entity.TransactionEntity;
import java.util.List;

public interface TransactionRepository  extends JpaRepository<TransactionEntity, Long>{
    List<TransactionEntity> findByTransactionAccountNumber(Long transactionAccountNumber);
}
