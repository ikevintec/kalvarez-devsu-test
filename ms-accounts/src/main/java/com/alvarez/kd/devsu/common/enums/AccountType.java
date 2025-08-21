package com.alvarez.kd.devsu.common.enums;

import lombok.Getter;

/**
 * Enum representing the type of bank account.
 */
@Getter
public enum AccountType {
    SAVINGS("Savings"),
    CHECKING("Checking");

    private final String displayName;

    AccountType(String displayName) {
        this.displayName = displayName;
    }
}
