package com.alvarez.kd.devsu.adapter.out.persistence.mapper;

import com.alvarez.kd.devsu.adapter.out.persistence.entity.TransactionEntity;
import com.alvarez.kd.devsu.domain.Transaction;

public class TransactionEntityMapper {

    public static Transaction entityToDomain(TransactionEntity transactionEntity) {
        return Transaction.builder()
                .id(transactionEntity.getId())
                .transactionDate(transactionEntity.getTransactionDate())
                .transactionType(transactionEntity.getTransactionType()) // Direct assignment - same enum
                .amount(transactionEntity.getAmount())
                .description(transactionEntity.getDescription())
                .balance(transactionEntity.getBalance())
                .accountId(transactionEntity.getAccountId())
                .build();
    }

    public static TransactionEntity domainToEntity(Transaction transaction) {
        return TransactionEntity.builder()
                .id(transaction.getId())
                .transactionDate(transaction.getTransactionDate())
                .transactionType(transaction.getTransactionType()) // Direct assignment - same enum
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .balance(transaction.getBalance())
                .accountId(transaction.getAccountId())
                .build();
    }
}
