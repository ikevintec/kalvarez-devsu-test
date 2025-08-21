package com.alvarez.kd.devsu.application.port.in;

import com.alvarez.kd.devsu.domain.Transaction;

import java.util.List;

public interface TransactionPort {
    List<Transaction> findAll();
    Transaction findById(Long id);
    List<Transaction> findByAccountId(Long accountId);
    Transaction create(Transaction transaction);
    void delete(Long id);
}
