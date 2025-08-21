package com.alvarez.kd.devsu.adapter.out.persistence.mapper;

import com.alvarez.kd.devsu.adapter.out.persistence.entity.AccountEntity;
import com.alvarez.kd.devsu.domain.Account;

public class AccountEntityMapper {

    public static Account entityToDomain(AccountEntity accountEntity) {
        return Account.builder()
                .id(accountEntity.getId())
                .accountNumber(accountEntity.getAccountNumber())
                .accountType(accountEntity.getAccountType()) // Direct assignment - same enum
                .initialBalance(accountEntity.getInitialBalance())
                .currentBalance(accountEntity.getCurrentBalance())
                .status(accountEntity.getStatus())
                .clientId(accountEntity.getClientId())
                .build();
    }

    public static AccountEntity domainToEntity(Account account) {
        return AccountEntity.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType()) // Direct assignment - same enum
                .initialBalance(account.getInitialBalance())
                .currentBalance(account.getCurrentBalance())
                .status(account.getStatus())
                .clientId(account.getClientId())
                .build();
    }
}
