package com.alvarez.kd.devsu.common.enums;

import lombok.Getter;

@Getter
public enum TransactionType {
    INCOME("Income"),
    EGRESS("Egress");

    private final String displayName;

    TransactionType(String displayName) {
        this.displayName = displayName;
    }

}
