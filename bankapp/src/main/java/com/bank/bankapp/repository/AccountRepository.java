package com.bank.bankapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.bankapp.entity.AccountEntity;

public interface AccountRepository extends JpaRepository<AccountEntity, Long>{
    // Interacts with database for CRUD operations
}
