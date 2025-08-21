package com.alvarez.kd.devsu.application.service;

import com.alvarez.kd.devsu.application.port.in.AccountEventPort;
import com.alvarez.kd.devsu.application.port.in.AccountPort;
import com.alvarez.kd.devsu.application.port.out.AccountOperationsPort;
import com.alvarez.kd.devsu.application.port.out.ClientValidationPort;
import com.alvarez.kd.devsu.application.port.out.EventPublisherPort;
import com.alvarez.kd.devsu.common.UseCase;
import com.alvarez.kd.devsu.domain.Account;
import com.alvarez.kd.devsu.domain.ClientAccountCountEvent;
import com.alvarez.kd.devsu.domain.events.AccountEvent;
import com.alvarez.kd.devsu.domain.exceptions.ApplicationException;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Account operations service
 */
@Slf4j
@UseCase
@AllArgsConstructor
public class AccountService implements AccountPort, AccountEventPort {

    private final AccountOperationsPort accountOperationsPort;
    private final ClientValidationPort clientValidationPort;
    private final ApplicationEventPublisher eventPublisher;
    private final EventPublisherPort eventPublisherPort;




    @Override
    public List<Account> findAll() {
        return accountOperationsPort.findAll();
    }


    @Override
    public Account findById(Long id) {
        Account account = accountOperationsPort.findById(id);
        if (account == null) {
            throw new ApplicationException(
                    "account_not_found",
                    String.format("Account with ID %s not found", id),
                    HttpStatus.NOT_FOUND
            );
        }
        return account;
    }


    @Override
    public List<Account> findByClientId(Long clientId) {
        return accountOperationsPort.findByClientId(clientId);
    }


    @Override
    public Account create(Account account) {
        validateAccountForCreation(account);
        

        if (account.getInitialBalance() != null) {
            account.setCurrentBalance(account.getInitialBalance());
        } else {
            account.setInitialBalance(BigDecimal.ZERO);
            account.setCurrentBalance(BigDecimal.ZERO);
        }
        
        Account savedAccount = accountOperationsPort.save(account);
        
        // Publish account created event
        eventPublisher.publishEvent(new AccountEvent(savedAccount.getClientId(), "ACCOUNT_CREATED"));
        
        return savedAccount;
    }


    @Override
    public Account update(Long id, Account account) {
        // Verify account exists
        Account existingAccount = accountOperationsPort.findById(id);
        if (existingAccount == null) {
            throw new ApplicationException(
                    "account_not_found",
                    String.format("Account with ID %s not found", id),
                    HttpStatus.NOT_FOUND
            );
        }

        // Validate that balance fields are not being modified (defensive programming)
        if (account.getInitialBalance() != null && 
            !account.getInitialBalance().equals(existingAccount.getInitialBalance())) {
            throw new ApplicationException(
                    "initial_balance_immutable",
                    "Initial balance cannot be modified after account creation",
                    HttpStatus.BAD_REQUEST
            );
        }
        
        if (account.getCurrentBalance() != null && 
            !account.getCurrentBalance().equals(existingAccount.getCurrentBalance())) {
            throw new ApplicationException(
                    "current_balance_not_updatable",
                    "Current balance cannot be updated directly - it's managed through transactions",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Set the ID for the update
        account.setId(id);
        
        // ALWAYS preserve balance values - they are immutable through updates
        account.setInitialBalance(existingAccount.getInitialBalance());
        account.setCurrentBalance(existingAccount.getCurrentBalance());
        
        // Validate account data for update (excluding current account from uniqueness checks)
        validateAccountForUpdate(account, id);
        
        Account updatedAccount = accountOperationsPort.save(account);
        
        // Publish account updated event
        eventPublisher.publishEvent(new AccountEvent(updatedAccount.getClientId(), "ACCOUNT_UPDATED"));
        
        return updatedAccount;
    }


    @Override
    public void delete(Long id) {
        if (!accountOperationsPort.existsById(id)) {
            throw new ApplicationException(
                    "account_not_found",
                    String.format("Account with ID %s not found", id),
                    HttpStatus.NOT_FOUND
            );
        }
        accountOperationsPort.delete(id);
    }


    private void validateAccountForCreation(Account account) {
        // Account number validation
        if (account.getAccountNumber() == null || account.getAccountNumber().trim().isEmpty()) {
            throw new ApplicationException(
                    "account_number_required",
                    "Account number is required",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (accountOperationsPort.existsByAccountNumber(account.getAccountNumber())) {
            throw new ApplicationException(
                    "account_number_already_exists",
                    String.format("Account number %s already exists", account.getAccountNumber()),
                    HttpStatus.PRECONDITION_FAILED
            );
        }

        // Client ID validation
        if (account.getClientId() == null) {
            throw new ApplicationException(
                    "client_id_required",
                    "Client ID is required",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Validate client exists and is active in external microservice
        if (!clientValidationPort.existsAndIsActive(account.getClientId())) {
            throw new ApplicationException(
                    "client_not_found_or_inactive",
                    String.format("Client with ID %s not found or is inactive", account.getClientId()),
                    HttpStatus.BAD_REQUEST
            );
        }

        // Initial balance validation
        if (account.getInitialBalance() != null && account.getInitialBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new ApplicationException(
                    "negative_initial_balance",
                    "Initial balance cannot be negative",
                    HttpStatus.BAD_REQUEST
            );
        }
    }


    private void validateAccountForUpdate(Account account, Long excludeId) {
        // Account number validation
        if (account.getAccountNumber() == null || account.getAccountNumber().trim().isEmpty()) {
            throw new ApplicationException(
                    "account_number_required",
                    "Account number is required",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (accountOperationsPort.existsByAccountNumberExcludingId(account.getAccountNumber(), excludeId)) {
            throw new ApplicationException(
                    "account_number_already_exists",
                    String.format("Account number %s already exists", account.getAccountNumber()),
                    HttpStatus.PRECONDITION_FAILED
            );
        }

        // Client ID validation
        if (account.getClientId() == null) {
            throw new ApplicationException(
                    "client_id_required",
                    "Client ID is required",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Validate client exists and is active in external microservice (only if clientId changed)
        Account existingAccount = accountOperationsPort.findById(excludeId);
        if (existingAccount != null && !account.getClientId().equals(existingAccount.getClientId())) {
            if (!clientValidationPort.existsAndIsActive(account.getClientId())) {
                throw new ApplicationException(
                        "client_not_found_or_inactive",
                        String.format("Client with ID %s not found or is inactive", account.getClientId()),
                        HttpStatus.BAD_REQUEST
                );
            }
        }
    }


    @Override
    public void handleAccountEvent(Long clientId, String eventType) {
        try {
            var clientAccounts = accountOperationsPort.findByClientId(clientId);
            
            long activeAccountsCount = clientAccounts.stream()
                    .filter(Account::getStatus)
                    .count();
            
            var event = new ClientAccountCountEvent(
                    clientId,
                    (int) activeAccountsCount,
                    LocalDateTime.now(),
                    eventType
            );
            
            eventPublisherPort.publishClientAccountCountEvent(event);
            
            log.info("Published event for client {} with {} active accounts", clientId, activeAccountsCount);
        } catch (Exception e) {
            log.error("Error publishing account event for client {}: {}", clientId, e.getMessage());
        }
    }
}
