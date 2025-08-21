package com.alvarez.kd.devsu.application.service;

import com.alvarez.kd.devsu.application.port.out.AccountOperationsPort;
import com.alvarez.kd.devsu.application.port.out.TransactionOperationsPort;
import com.alvarez.kd.devsu.common.enums.AccountType;
import com.alvarez.kd.devsu.common.enums.TransactionType;
import com.alvarez.kd.devsu.domain.Account;
import com.alvarez.kd.devsu.domain.Transaction;
import com.alvarez.kd.devsu.domain.exceptions.ApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionOperationsPort transactionOperationsPort;

    @Mock
    private AccountOperationsPort accountOperationsPort;

    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService(transactionOperationsPort, accountOperationsPort);
    }

    @Test
    void create_SetsTransactionTypeToIncome_WhenAmountIsPositive() {
        // Given
        Account account = Account.builder()
                .id(1L)
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .currentBalance(BigDecimal.valueOf(1000))
                .build();

        Transaction transaction = Transaction.builder()
                .amount(BigDecimal.valueOf(500)) // Positive amount
                .description("Salary deposit from employer")
                .accountId(1L)
                .build();

        Transaction savedTransaction = Transaction.builder()
                .id(1L)
                .transactionDate(LocalDateTime.now())
                .transactionType(TransactionType.INCOME)
                .amount(BigDecimal.valueOf(500))
                .description("Salary deposit from employer")
                .balance(BigDecimal.valueOf(1500))
                .accountId(1L)
                .build();

        when(accountOperationsPort.findById(1L)).thenReturn(account);
        when(transactionOperationsPort.save(any(Transaction.class))).thenReturn(savedTransaction);
        when(accountOperationsPort.save(any(Account.class))).thenReturn(account);

        // When
        Transaction result = transactionService.create(transaction);

        // Then
        assertEquals(TransactionType.INCOME, result.getTransactionType());
        assertEquals(BigDecimal.valueOf(500), result.getAmount());
        assertEquals("Salary deposit from employer", result.getDescription());
        assertEquals(BigDecimal.valueOf(1500), result.getBalance());
    }

    @Test
    void create_SetsTransactionTypeToEgress_WhenAmountIsNegative() {
        // Given
        Account account = Account.builder()
                .id(1L)
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .currentBalance(BigDecimal.valueOf(1000))
                .build();

        Transaction transaction = Transaction.builder()
                .amount(BigDecimal.valueOf(-300)) // Negative amount
                .description("ATM withdrawal at Main Street")
                .accountId(1L)
                .build();

        Transaction savedTransaction = Transaction.builder()
                .id(1L)
                .transactionDate(LocalDateTime.now())
                .transactionType(TransactionType.EGRESS)
                .amount(BigDecimal.valueOf(-300))
                .description("ATM withdrawal at Main Street")
                .balance(BigDecimal.valueOf(700))
                .accountId(1L)
                .build();

        when(accountOperationsPort.findById(1L)).thenReturn(account);
        when(transactionOperationsPort.save(any(Transaction.class))).thenReturn(savedTransaction);
        when(accountOperationsPort.save(any(Account.class))).thenReturn(account);

        // When
        Transaction result = transactionService.create(transaction);

        // Then
        assertEquals(TransactionType.EGRESS, result.getTransactionType());
        assertEquals(BigDecimal.valueOf(-300), result.getAmount());
        assertEquals("ATM withdrawal at Main Street", result.getDescription());
        assertEquals(BigDecimal.valueOf(700), result.getBalance());
    }

    @Test
    void create_ThrowsException_WhenAmountIsZero() {
        // Given
        Transaction transaction = Transaction.builder()
                .amount(BigDecimal.ZERO) // Zero amount
                .description("Invalid zero amount transaction")
                .accountId(1L)
                .build();

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transactionService.create(transaction));

        assertEquals("invalid_amount", exception.getErrorCode());
        assertEquals("Transaction amount cannot be zero", exception.getMessage());

        verify(accountOperationsPort, never()).findById(any());
        verify(transactionOperationsPort, never()).save(any());
    }

    @Test
    void create_ThrowsException_WhenInsufficientBalance() {
        // Given
        Account account = Account.builder()
                .id(1L)
                .accountNumber("ACC-001")
                .accountType(AccountType.SAVINGS)
                .currentBalance(BigDecimal.valueOf(100))
                .build();

        Transaction transaction = Transaction.builder()
                .amount(BigDecimal.valueOf(-500)) // Withdrawal larger than balance
                .description("Large withdrawal attempt")
                .accountId(1L)
                .build();

        when(accountOperationsPort.findById(1L)).thenReturn(account);

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transactionService.create(transaction));

        assertEquals("insufficient_balance", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("Insufficient balance"));
        assertTrue(exception.getMessage().contains("Current: 100"));
        assertTrue(exception.getMessage().contains("Transaction amount: -500"));

        verify(transactionOperationsPort, never()).save(any());
    }

    @Test
    void delete_CreatesCompensatingIncomeTransaction_WhenDeletingEgressTransaction() {
        // Given - Original EGRESS transaction to be "deleted"
        Long transactionIdToDelete = 1L;
        Account account = Account.builder()
                .id(1L)
                .currentBalance(BigDecimal.valueOf(800)) // After the original withdrawal
                .build();

        Transaction originalEgressTransaction = Transaction.builder()
                .id(transactionIdToDelete)
                .transactionType(TransactionType.EGRESS)
                .amount(BigDecimal.valueOf(-200)) // Original withdrawal
                .description("ATM withdrawal at Main Street")
                .accountId(1L)
                .build();

        // Expected compensating transaction (INCOME to reverse the EGRESS)
        Transaction compensatingTransaction = Transaction.builder()
                .id(2L)
                .transactionType(TransactionType.INCOME)
                .amount(BigDecimal.valueOf(200)) // Positive amount to compensate
                .description("Reembolso por anulación (ATM withdrawal at Main Street)")
                .balance(BigDecimal.valueOf(1000)) // Back to original balance
                .accountId(1L)
                .build();

        when(transactionOperationsPort.findById(transactionIdToDelete)).thenReturn(originalEgressTransaction);
        when(accountOperationsPort.findById(1L)).thenReturn(account);
        when(transactionOperationsPort.save(any(Transaction.class))).thenReturn(compensatingTransaction);
        when(accountOperationsPort.save(any(Account.class))).thenReturn(account);

        // When
        transactionService.delete(transactionIdToDelete);

        // Then - Verify compensating transaction was created
        verify(transactionOperationsPort).save(argThat(transaction -> 
            transaction.getAmount().compareTo(BigDecimal.valueOf(200)) == 0 &&
            transaction.getTransactionType() == TransactionType.INCOME &&
            transaction.getDescription().equals("Reembolso por anulación (ATM withdrawal at Main Street)") &&
            transaction.getAccountId().equals(1L)
        ));

        // Verify account balance was updated
        verify(accountOperationsPort).save(any(Account.class));
    }

    @Test
    void delete_CreatesCompensatingEgressTransaction_WhenDeletingIncomeTransaction() {
        // Given - Original INCOME transaction to be "deleted"
        Long transactionIdToDelete = 1L;
        Account account = Account.builder()
                .id(1L)
                .currentBalance(BigDecimal.valueOf(1500)) // After the original deposit
                .build();

        Transaction originalIncomeTransaction = Transaction.builder()
                .id(transactionIdToDelete)
                .transactionType(TransactionType.INCOME)
                .amount(BigDecimal.valueOf(500)) // Original deposit
                .description("Salary deposit from employer")
                .accountId(1L)
                .build();

        // Expected compensating transaction (EGRESS to reverse the INCOME)
        Transaction compensatingTransaction = Transaction.builder()
                .id(2L)
                .transactionType(TransactionType.EGRESS)
                .amount(BigDecimal.valueOf(-500)) // Negative amount to compensate
                .description("Cargo por anulación (Salary deposit from employer)")
                .balance(BigDecimal.valueOf(1000)) // Back to original balance
                .accountId(1L)
                .build();

        when(transactionOperationsPort.findById(transactionIdToDelete)).thenReturn(originalIncomeTransaction);
        when(accountOperationsPort.findById(1L)).thenReturn(account);
        when(transactionOperationsPort.save(any(Transaction.class))).thenReturn(compensatingTransaction);
        when(accountOperationsPort.save(any(Account.class))).thenReturn(account);

        // When
        transactionService.delete(transactionIdToDelete);

        // Then - Verify compensating transaction was created
        verify(transactionOperationsPort).save(argThat(transaction -> 
            transaction.getAmount().compareTo(BigDecimal.valueOf(-500)) == 0 &&
            transaction.getTransactionType() == TransactionType.EGRESS &&
            transaction.getDescription().equals("Cargo por anulación (Salary deposit from employer)") &&
            transaction.getAccountId().equals(1L)
        ));

        // Verify account balance was updated
        verify(accountOperationsPort).save(any(Account.class));
    }

    @Test
    void delete_HandlesNullDescription_InCompensatingTransaction() {
        // Given - Original transaction with null description
        Long transactionIdToDelete = 1L;
        Account account = Account.builder()
                .id(1L)
                .currentBalance(BigDecimal.valueOf(800))
                .build();

        Transaction originalTransaction = Transaction.builder()
                .id(transactionIdToDelete)
                .transactionType(TransactionType.EGRESS)
                .amount(BigDecimal.valueOf(-100))
                .description(null) // No description
                .accountId(1L)
                .build();

        when(transactionOperationsPort.findById(transactionIdToDelete)).thenReturn(originalTransaction);
        when(accountOperationsPort.findById(1L)).thenReturn(account);
        when(transactionOperationsPort.save(any(Transaction.class))).thenReturn(Transaction.builder().build());
        when(accountOperationsPort.save(any(Account.class))).thenReturn(account);

        // When
        transactionService.delete(transactionIdToDelete);

        // Then - Verify default description is used
        verify(transactionOperationsPort).save(argThat(transaction -> 
            transaction.getDescription().equals("Reembolso por anulación (Sin descripción)")
        ));
    }

    @Test
    void delete_ThrowsException_WhenTransactionNotFound() {
        // Given
        Long nonExistentTransactionId = 999L;

        when(transactionOperationsPort.findById(nonExistentTransactionId)).thenReturn(null);

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transactionService.delete(nonExistentTransactionId));

        assertEquals("transaction_not_found", exception.getErrorCode());
        assertEquals("Transaction with ID 999 not found", exception.getMessage());

        // Verify no compensating transaction was created
        verify(transactionOperationsPort, never()).save(any());
        verify(accountOperationsPort, never()).save(any());
    }
}
