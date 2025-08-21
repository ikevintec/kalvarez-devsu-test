package com.alvarez.kd.devsu.application.port.out;

import com.alvarez.kd.devsu.domain.Transaction;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionOperationsPort {
    List<Transaction> findAll();
    Transaction findById(Long id);
    List<Transaction> findByAccountId(Long accountId);
    Transaction save(Transaction transaction);
    void delete(Long id);
    Boolean existsById(Long id);
    
    List<Transaction> findByClientIdAndDateRange(Long clientId, LocalDateTime startDateTime, LocalDateTime endDateTime);
    List<Transaction> findByAccountIdsAndDateRange(List<Long> accountIds, LocalDateTime startDateTime, LocalDateTime endDateTime);
}
