package com.alvarez.kd.devsu.adapter.in.web.dto;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String accountNumber,
        String accountType,
        BigDecimal initialBalance,
        BigDecimal currentBalance,
        Boolean status,
        Long clientId
) {}
