package com.alvarez.kd.devsu.adapter.in.web.dto;

import com.alvarez.kd.devsu.application.port.out.ClientValidationPort;
import com.alvarez.kd.devsu.common.enums.AccountType;
import com.alvarez.kd.devsu.common.enums.TransactionType;
import com.alvarez.kd.devsu.domain.Account;
import com.alvarez.kd.devsu.domain.AccountStatement;
import com.alvarez.kd.devsu.domain.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class AccountStatementDtoMapper {

    public static AccountStatementResponse domainToDto(AccountStatement statement, ClientValidationPort.ClientInfo clientInfo) {
        
        List<AccountStatementDetail> accountDetails = statement.getAccounts().stream()
                .map(account -> mapAccountToDetail(account, statement.getTransactionsByAccount().get(account.getId())))
                .toList();
        
        // Calculate summary information
        int totalTransactions = accountDetails.stream()
                .mapToInt(AccountStatementDetail::getTotalTransactions)
                .sum();
        
        return AccountStatementResponse.builder()
                .clientId(statement.getClientId())
                .clientName(clientInfo != null ? clientInfo.getClientName() : "Unknown Client")
                .reportGeneratedAt(statement.getReportGeneratedAt())
                .startDate(statement.getStartDateStr())
                .endDate(statement.getEndDateStr())
                .accounts(accountDetails)
                .totalAccounts(accountDetails.size())
                .totalTransactions(totalTransactions)
                .build();
    }

    private static AccountStatementDetail mapAccountToDetail(Account account, List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            return AccountStatementDetail.builder()
                    .accountId(account.getId())
                    .accountNumber(account.getAccountNumber())
                    .accountType(account.getAccountType().name())
                    .currentBalance(account.getCurrentBalance())
                    .status(account.getStatus())
                    .transactions(List.of())
                    .totalTransactions(0)
                    .totalIncome(BigDecimal.ZERO)
                    .totalEgress(BigDecimal.ZERO)
                    .netMovement(BigDecimal.ZERO)
                    .build();
        }
        
        List<TransactionResponse> transactionResponses = transactions.stream()
                .map(TransactionDtoMapper::domainToDto)
                .toList();
        
        BigDecimal totalIncome = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .map(BigDecimal::abs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalEgress = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.EGRESS)
                .map(Transaction::getAmount)
                .map(BigDecimal::abs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal netMovement = totalIncome.subtract(totalEgress);
        
        return AccountStatementDetail.builder()
                .accountId(account.getId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType().name())
                .currentBalance(account.getCurrentBalance())
                .status(account.getStatus())
                .transactions(transactionResponses)
                .totalTransactions(transactions.size())
                .totalIncome(totalIncome)
                .totalEgress(totalEgress)
                .netMovement(netMovement)
                .build();
    }
}
