package com.alvarez.kd.devsu.domain;

import com.alvarez.kd.devsu.common.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {

    private Long id;
    private LocalDateTime transactionDate;
    private TransactionType transactionType;
    private BigDecimal amount;
    private String description; // Description of the transaction (transfer, payment, purchase, etc.)
    private BigDecimal balance; // Account balance after this transaction
    private Long accountId; // Reference to account
}
