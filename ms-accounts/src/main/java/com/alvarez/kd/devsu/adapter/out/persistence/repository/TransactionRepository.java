package com.alvarez.kd.devsu.adapter.out.persistence.repository;

import com.alvarez.kd.devsu.adapter.out.persistence.entity.TransactionEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    
    List<TransactionEntity> findByAccountId(Long accountId);
    
    List<TransactionEntity> findByAccountIdOrderByTransactionDateDesc(Long accountId);
    
    @Query("""
            SELECT t FROM TransactionEntity t 
            JOIN AccountEntity a ON t.accountId = a.id 
            WHERE a.clientId = :clientId 
            AND t.transactionDate >= :startDateTime 
            AND t.transactionDate <= :endDateTime 
            ORDER BY t.transactionDate DESC
            """)
    List<TransactionEntity> findByClientIdAndDateRange(
            @Param("clientId") Long clientId,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime
    );
    
    List<TransactionEntity> findByAccountIdInAndTransactionDateBetweenOrderByTransactionDateDesc(
            List<Long> accountIds, 
            LocalDateTime startDateTime, 
            LocalDateTime endDateTime
    );
}
