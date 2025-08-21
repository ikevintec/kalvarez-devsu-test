package com.alvarez.kd.devsu.application.service;

import com.alvarez.kd.devsu.application.port.in.ReportPort;
import com.alvarez.kd.devsu.application.port.out.AccountOperationsPort;
import com.alvarez.kd.devsu.application.port.out.ClientValidationPort;
import com.alvarez.kd.devsu.application.port.out.TransactionOperationsPort;
import com.alvarez.kd.devsu.common.UseCase;
import com.alvarez.kd.devsu.domain.Account;
import com.alvarez.kd.devsu.domain.AccountStatement;
import com.alvarez.kd.devsu.domain.Transaction;
import com.alvarez.kd.devsu.domain.exceptions.ApplicationException;

import org.springframework.http.HttpStatus;

import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Report generation service
 */
@Slf4j
@UseCase
@AllArgsConstructor
public class ReportService implements ReportPort {

    private final AccountOperationsPort accountOperationsPort;
    private final TransactionOperationsPort transactionOperationsPort;
    private final ClientValidationPort clientValidationPort;



    @Override
    public AccountStatement generateAccountStatement(Long clientId, String startDate, String endDate) {
        validateClient(clientId);
        
        AccountStatement statement = AccountStatement.builder()
                .clientId(clientId)
                .startDateStr(startDate)
                .endDateStr(endDate)
                .build();
        
        processAndValidateDateRange(statement);
        
        List<Account> clientAccounts = accountOperationsPort.findByClientId(clientId);
        if (clientAccounts.isEmpty()) {
            throw new ApplicationException("no_accounts_found",
                    String.format("No accounts found for client %s", clientId), HttpStatus.NOT_FOUND);
        }
        
        List<Transaction> transactions = transactionOperationsPort.findByClientIdAndDateRange(
                clientId, statement.getStartDateTime(), statement.getEndDateTime());
        
        Map<Long, List<Transaction>> transactionsByAccount = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getAccountId));
        
        statement.setAccounts(clientAccounts);
        statement.setTransactionsByAccount(transactionsByAccount);
        
        return statement;
    }

    private void validateClient(Long clientId) {
        try {
            boolean clientExists = clientValidationPort.existsAndIsActive(clientId);
            if (!clientExists) {
                throw new ApplicationException("client_not_found_or_inactive",
                        String.format("Client with ID %s not found or is inactive", clientId), HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.warn("Client validation failed for clientId {}, proceeding with report generation: {}", 
                    clientId, e.getMessage());
        }
    }

    private void processAndValidateDateRange(AccountStatement statement) {
        try {
            statement.processDateRange();
        } catch (DateTimeParseException e) {
            throw new ApplicationException("invalid_date_format", "Date format must be YYYY-MM-DD", HttpStatus.BAD_REQUEST);
        }

        if (!statement.isValidDateRange()) {
            throw new ApplicationException("invalid_date_range", "Start date must be before or equal to end date", HttpStatus.BAD_REQUEST);
        }

        if (!statement.isDateRangeWithinLimit()) {
            throw new ApplicationException("date_range_too_large", "Date range cannot exceed 1 year", HttpStatus.BAD_REQUEST);
        }
    }
}
