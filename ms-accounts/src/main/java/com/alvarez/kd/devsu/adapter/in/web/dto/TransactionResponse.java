package com.alvarez.kd.devsu.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime transactionDate,
        String transactionType,
        BigDecimal amount,
        String description,
        BigDecimal balance,
        Long accountId
) {}
