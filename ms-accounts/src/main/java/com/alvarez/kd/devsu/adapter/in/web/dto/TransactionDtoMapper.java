package com.alvarez.kd.devsu.adapter.in.web.dto;

import com.alvarez.kd.devsu.domain.Transaction;

public class TransactionDtoMapper {

    public static Transaction dtoToDomain(TransactionRequest transactionRequest) {
        return Transaction.builder()
                // Note: transactionDate is intentionally NOT set here - it will be set by the service with current system time
                // Note: transactionType is intentionally NOT set here - it will be determined from amount sign by the service
                .amount(transactionRequest.getAmount())
                .description(transactionRequest.getDescription())
                .accountId(transactionRequest.getAccountId())
                .build();
    }

    public static TransactionResponse domainToDto(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionDate(),
                transaction.getTransactionType().name(),
                transaction.getAmount(),
                transaction.getDescription(),
                transaction.getBalance(),
                transaction.getAccountId()
        );
    }
}
