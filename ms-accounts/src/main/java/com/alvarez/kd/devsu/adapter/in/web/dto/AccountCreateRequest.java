package com.alvarez.kd.devsu.adapter.in.web.dto;

import com.alvarez.kd.devsu.common.enums.AccountType;
import lombok.Data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * DTO for creating a new account.
 * The initialBalance can only be set during account creation.
 */
@Data
public class AccountCreateRequest {

    @NotBlank(message = "The accountNumber field is required")
    private String accountNumber;

    @NotNull(message = "The accountType field is required")
    private AccountType accountType; // SAVINGS or CHECKING enum

    @DecimalMin(value = "0.0", inclusive = true, message = "Initial balance cannot be negative")
    private BigDecimal initialBalance;

    @NotNull(message = "The status field is required")
    private Boolean status;

    @NotNull(message = "The clientId field is required")
    private Long clientId;
}
