package com.alvarez.kd.devsu.adapter.in.web.dto;

import lombok.Data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * DTO for creating transactions.
 * Note: transactionDate and transactionType are automatically set by the system.
 * Amount can be positive (income) or negative (egress).
 */
@Data
public class TransactionRequest {

    // transactionType field removed - automatically determined from amount sign

    @NotNull(message = "The amount field is required")
    @DecimalMin(value = "-999999999.99", message = "Amount cannot be less than -999999999.99")
    @DecimalMax(value = "999999999.99", message = "Amount cannot be greater than 999999999.99")
    private BigDecimal amount; // Positive = income, Negative = egress

    private String description; // Description of the transaction (optional)

    @NotNull(message = "The accountId field is required")
    private Long accountId;
}
