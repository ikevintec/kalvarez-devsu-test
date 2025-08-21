package com.alvarez.kd.devsu.adapter.in.web.dto;

import com.alvarez.kd.devsu.domain.Account;

public class AccountDtoMapper {

    /**
     * Maps AccountCreateRequest to Account domain object for creation.
     * Includes initialBalance which can only be set during creation.
     */
    public static Account createRequestToDomain(AccountCreateRequest accountCreateRequest) {
        return Account.builder()
                .accountNumber(accountCreateRequest.getAccountNumber())
                .accountType(accountCreateRequest.getAccountType()) // Direct enum assignment
                .initialBalance(accountCreateRequest.getInitialBalance())
                .status(accountCreateRequest.getStatus())
                .clientId(accountCreateRequest.getClientId())
                .build();
    }

    /**
     * Maps AccountUpdateRequest to Account domain object for updates.
     * Excludes initialBalance and currentBalance as they cannot be updated directly.
     */
    public static Account updateRequestToDomain(AccountUpdateRequest accountUpdateRequest) {
        return Account.builder()
                .accountNumber(accountUpdateRequest.getAccountNumber())
                .accountType(accountUpdateRequest.getAccountType()) // Direct enum assignment
                .status(accountUpdateRequest.getStatus())
                .clientId(accountUpdateRequest.getClientId())
                // Note: initialBalance and currentBalance are intentionally not set
                // They will be preserved from the existing account during update
                .build();
    }

    /**
     * Maps Account domain object to AccountResponse DTO.
     */
    public static AccountResponse domainToDto(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType().name(),
                account.getInitialBalance(),
                account.getCurrentBalance(),
                account.getStatus(),
                account.getClientId()
        );
    }
}
