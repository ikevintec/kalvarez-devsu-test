package com.alvarez.kd.devsu.adapter.in.web.dto;

import com.alvarez.kd.devsu.common.enums.AccountType;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO for updating an existing account.
 * Note: initialBalance and currentBalance cannot be updated - they are managed automatically.
 * Only accountNumber, accountType, status, and clientId can be modified.
 */
@Data
public class AccountUpdateRequest {

    @NotBlank(message = "The accountNumber field is required")
    private String accountNumber;

    @NotNull(message = "The accountType field is required")
    private AccountType accountType; // SAVINGS or CHECKING enum

    @NotNull(message = "The status field is required")
    private Boolean status;

    @NotNull(message = "The clientId field is required")
    private Long clientId;
    
}
