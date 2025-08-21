package com.alvarez.kd.devsu.application.service;

import com.alvarez.kd.devsu.application.port.out.AccountOperationsPort;
import com.alvarez.kd.devsu.application.port.out.ClientValidationPort;
import com.alvarez.kd.devsu.application.port.out.EventPublisherPort;
import com.alvarez.kd.devsu.common.enums.AccountType;
import com.alvarez.kd.devsu.domain.Account;
import com.alvarez.kd.devsu.domain.exceptions.ApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountOperationsPort accountOperationsPort;

    @Mock
    private ClientValidationPort clientValidationPort;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private EventPublisherPort eventPublisherPort;

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService(accountOperationsPort, clientValidationPort, eventPublisher, eventPublisherPort);
    }

    @Test
    void create_SetsInitialBalanceAsCurrentBalance() {
        // Given
        Account newAccount = Account.builder()
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .initialBalance(BigDecimal.valueOf(1000))
                .status(true)
                .clientId(1L)
                .build();

        Account savedAccount = Account.builder()
                .id(1L)
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .initialBalance(BigDecimal.valueOf(1000))
                .currentBalance(BigDecimal.valueOf(1000))
                .status(true)
                .clientId(1L)
                .build();

        when(accountOperationsPort.existsByAccountNumber("ACC-001")).thenReturn(false);
        when(clientValidationPort.existsAndIsActive(1L)).thenReturn(true);
        when(accountOperationsPort.save(any(Account.class))).thenReturn(savedAccount);

        // When
        Account result = accountService.create(newAccount);

        // Then
        assertEquals(BigDecimal.valueOf(1000), result.getInitialBalance());
        assertEquals(BigDecimal.valueOf(1000), result.getCurrentBalance());
        verify(accountOperationsPort).save(any(Account.class));
    }

    @Test
    void update_PreservesInitialBalanceAndCurrentBalance() {
        // Given
        Long accountId = 1L;
        Account existingAccount = Account.builder()
                .id(accountId)
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .initialBalance(BigDecimal.valueOf(1000))
                .currentBalance(BigDecimal.valueOf(1200))
                .status(true)
                .clientId(1L)
                .build();

        Account updateAccount = Account.builder()
                .accountNumber("ACC-001-UPDATED")
                .accountType(AccountType.CHECKING)
                .status(false)
                .clientId(2L)
                .build();

        Account savedAccount = Account.builder()
                .id(accountId)
                .accountNumber("ACC-001-UPDATED")
                .accountType(AccountType.CHECKING)
                .initialBalance(BigDecimal.valueOf(1000)) // Preserved
                .currentBalance(BigDecimal.valueOf(1200)) // Preserved
                .status(false)
                .clientId(2L)
                .build();

        when(accountOperationsPort.findById(accountId)).thenReturn(existingAccount);
        when(accountOperationsPort.existsByAccountNumberExcludingId("ACC-001-UPDATED", accountId)).thenReturn(false);
        when(clientValidationPort.existsAndIsActive(2L)).thenReturn(true);
        when(accountOperationsPort.save(any(Account.class))).thenReturn(savedAccount);

        // When
        Account result = accountService.update(accountId, updateAccount);

        // Then
        assertEquals(BigDecimal.valueOf(1000), result.getInitialBalance()); // Preserved
        assertEquals(BigDecimal.valueOf(1200), result.getCurrentBalance()); // Preserved
        assertEquals("ACC-001-UPDATED", result.getAccountNumber()); // Updated
        assertEquals(AccountType.CHECKING, result.getAccountType()); // Updated
        assertFalse(result.getStatus()); // Updated
        assertEquals(2L, result.getClientId()); // Updated
    }

    @Test
    void update_ThrowsException_WhenTryingToModifyInitialBalance() {
        // Given
        Long accountId = 1L;
        Account existingAccount = Account.builder()
                .id(accountId)
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .initialBalance(BigDecimal.valueOf(1000))
                .currentBalance(BigDecimal.valueOf(1200))
                .status(true)
                .clientId(1L)
                .build();

        Account updateAccount = Account.builder()
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .initialBalance(BigDecimal.valueOf(2000)) // Trying to modify
                .status(true)
                .clientId(1L)
                .build();

        when(accountOperationsPort.findById(accountId)).thenReturn(existingAccount);

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, 
                () -> accountService.update(accountId, updateAccount));
        
        assertEquals("initial_balance_immutable", exception.getErrorCode());
        assertEquals("Initial balance cannot be modified after account creation", exception.getMessage());
        
        verify(accountOperationsPort, never()).save(any());
    }

    @Test
    void update_ThrowsException_WhenTryingToModifyCurrentBalance() {
        // Given
        Long accountId = 1L;
        Account existingAccount = Account.builder()
                .id(accountId)
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .initialBalance(BigDecimal.valueOf(1000))
                .currentBalance(BigDecimal.valueOf(1200))
                .status(true)
                .clientId(1L)
                .build();

        Account updateAccount = Account.builder()
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .currentBalance(BigDecimal.valueOf(1500)) // Trying to modify
                .status(true)
                .clientId(1L)
                .build();

        when(accountOperationsPort.findById(accountId)).thenReturn(existingAccount);

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, 
                () -> accountService.update(accountId, updateAccount));
        
        assertEquals("current_balance_not_updatable", exception.getErrorCode());
        assertEquals("Current balance cannot be updated directly - it's managed through transactions", exception.getMessage());
        
        verify(accountOperationsPort, never()).save(any());
    }

    @Test
    void create_ThrowsException_WhenClientNotFoundOrInactive() {
        // Given
        Account newAccount = Account.builder()
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .initialBalance(BigDecimal.valueOf(1000))
                .status(true)
                .clientId(999L) // Non-existent client
                .build();

        when(accountOperationsPort.existsByAccountNumber("ACC-001")).thenReturn(false);
        when(clientValidationPort.existsAndIsActive(999L)).thenReturn(false);

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> accountService.create(newAccount));

        assertEquals("client_not_found_or_inactive", exception.getErrorCode());
        assertEquals("Client with ID 999 not found or is inactive", exception.getMessage());

        verify(accountOperationsPort, never()).save(any());
    }

    @Test
    void update_ThrowsException_WhenNewClientNotFoundOrInactive() {
        // Given
        Long accountId = 1L;
        Account existingAccount = Account.builder()
                .id(accountId)
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .initialBalance(BigDecimal.valueOf(1000))
                .currentBalance(BigDecimal.valueOf(1200))
                .status(true)
                .clientId(1L)
                .build();

        Account updateAccount = Account.builder()
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .status(true)
                .clientId(999L) // Changing to non-existent client
                .build();

        when(accountOperationsPort.findById(accountId)).thenReturn(existingAccount);
        when(accountOperationsPort.existsByAccountNumberExcludingId("ACC-001", accountId)).thenReturn(false);
        when(clientValidationPort.existsAndIsActive(999L)).thenReturn(false);

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> accountService.update(accountId, updateAccount));

        assertEquals("client_not_found_or_inactive", exception.getErrorCode());
        assertEquals("Client with ID 999 not found or is inactive", exception.getMessage());

        verify(accountOperationsPort, never()).save(any());
    }
}
