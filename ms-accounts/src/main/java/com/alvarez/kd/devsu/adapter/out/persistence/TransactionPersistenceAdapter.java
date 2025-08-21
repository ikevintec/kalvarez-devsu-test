package com.alvarez.kd.devsu.adapter.out.persistence;

import com.alvarez.kd.devsu.adapter.out.persistence.mapper.TransactionEntityMapper;
import com.alvarez.kd.devsu.adapter.out.persistence.repository.TransactionRepository;
import com.alvarez.kd.devsu.application.port.out.TransactionOperationsPort;
import com.alvarez.kd.devsu.common.PersistenceAdapter;
import com.alvarez.kd.devsu.domain.Transaction;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;

@PersistenceAdapter
@AllArgsConstructor
public class TransactionPersistenceAdapter implements TransactionOperationsPort {

    private final TransactionRepository transactionRepository;

    @Override
    public List<Transaction> findAll() {
        return transactionRepository.findAll().stream()
                .map(TransactionEntityMapper::entityToDomain)
                .toList();
    }

    @Override
    public Transaction findById(Long id) {
        return transactionRepository.findById(id)
                .map(TransactionEntityMapper::entityToDomain)
                .orElse(null);
    }

    @Override
    public List<Transaction> findByAccountId(Long accountId) {
        return transactionRepository.findByAccountIdOrderByTransactionDateDesc(accountId).stream()
                .map(TransactionEntityMapper::entityToDomain)
                .toList();
    }

    @Override
    public Transaction save(Transaction transaction) {
        return TransactionEntityMapper.entityToDomain(
                transactionRepository.save(TransactionEntityMapper.domainToEntity(transaction))
        );
    }

    @Override
    public void delete(Long id) {
        transactionRepository.deleteById(id);
    }

    @Override
    public Boolean existsById(Long id) {
        return transactionRepository.existsById(id);
    }

    @Override
    public List<Transaction> findByClientIdAndDateRange(Long clientId, LocalDateTime startDateTime, LocalDateTime endDateTime) {
        return transactionRepository.findByClientIdAndDateRange(clientId, startDateTime, endDateTime).stream()
                .map(TransactionEntityMapper::entityToDomain)
                .toList();
    }

    @Override
    public List<Transaction> findByAccountIdsAndDateRange(List<Long> accountIds, LocalDateTime startDateTime, LocalDateTime endDateTime) {
        return transactionRepository.findByAccountIdInAndTransactionDateBetweenOrderByTransactionDateDesc(accountIds, startDateTime, endDateTime).stream()
                .map(TransactionEntityMapper::entityToDomain)
                .toList();
    }
}
