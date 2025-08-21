package com.alvarez.kd.devsu.adapter.in.web.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


@Data
@Builder
public class AccountStatementDetail {

    private Long accountId;
    private String accountNumber;
    private String accountType;
    private BigDecimal currentBalance;
    private Boolean status;
    
    // Transactions for this account in the requested date range
    private List<TransactionResponse> transactions;
    
    // Summary information for the period
    private int totalTransactions;
    private BigDecimal totalIncome;    // Sum of all INCOME transactions
    private BigDecimal totalEgress;    // Sum of all EGRESS transactions
    private BigDecimal netMovement;    // totalIncome - totalEgress
}
