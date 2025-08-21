package com.alvarez.kd.devsu.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountStatement {

    private Long clientId;
    private String startDateStr; // YYYY-MM-DD format
    private String endDateStr;   // YYYY-MM-DD format
    private LocalDateTime reportGeneratedAt;
    
    // Processed date range (with time boundaries)
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    
    // Results
    private List<Account> accounts;
    private Map<Long, List<Transaction>> transactionsByAccount; // Grouped by account ID

    public void processDateRange() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        LocalDate startDate = LocalDate.parse(startDateStr, formatter);
        LocalDate endDate = LocalDate.parse(endDateStr, formatter);
        
        this.startDateTime = startDate.atStartOfDay();
        this.endDateTime = endDate.atTime(LocalTime.MAX);
        this.reportGeneratedAt = LocalDateTime.now();
    }

    public boolean isValidDateRange() {
        if (startDateTime == null || endDateTime == null) {
            return false;
        }
        return !startDateTime.isAfter(endDateTime);
    }

    public boolean isDateRangeWithinLimit() {
        if (startDateTime == null || endDateTime == null) {
            return false;
        }
        return startDateTime.isAfter(endDateTime.minusYears(1));
    }
}
