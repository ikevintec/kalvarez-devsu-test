package com.alvarez.kd.devsu.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;


@Data
@Builder
public class AccountStatementResponse {

    private Long clientId;
    private String clientName; // From external client service
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reportGeneratedAt;
    
    private String startDate; // Original request date (YYYY-MM-DD)
    private String endDate;   // Original request date (YYYY-MM-DD)
    
    // Account details grouped by account, each containing their transactions
    private List<AccountStatementDetail> accounts;
    
    // Summary information across all accounts
    private int totalAccounts;
    private int totalTransactions;
}
