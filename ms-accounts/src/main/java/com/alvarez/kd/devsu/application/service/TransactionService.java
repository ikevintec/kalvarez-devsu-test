package com.alvarez.kd.devsu.application.service;

import com.alvarez.kd.devsu.application.port.in.TransactionPort;
import com.alvarez.kd.devsu.application.port.out.AccountOperationsPort;
import com.alvarez.kd.devsu.application.port.out.TransactionOperationsPort;
import com.alvarez.kd.devsu.common.UseCase;
import com.alvarez.kd.devsu.common.enums.TransactionType;
import com.alvarez.kd.devsu.domain.Account;
import com.alvarez.kd.devsu.domain.Transaction;
import com.alvarez.kd.devsu.domain.exceptions.ApplicationException;

import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;

/**
 * Transaction operations service
 */
@UseCase
@AllArgsConstructor
public class TransactionService implements TransactionPort {

    private final TransactionOperationsPort transactionOperationsPort;
    private final AccountOperationsPort accountOperationsPort;





    @Override
    public List<Transaction> findAll() {
        return transactionOperationsPort.findAll();
    }


    @Override
    public Transaction findById(Long id) {
        Transaction transaction = transactionOperationsPort.findById(id);
        if (transaction == null) {
            throw new ApplicationException(
                    "transaction_not_found",
                    String.format("Transaction with ID %s not found", id),
                    HttpStatus.NOT_FOUND
            );
        }
        return transaction;
    }


    @Override
    public List<Transaction> findByAccountId(Long accountId) {
        return transactionOperationsPort.findByAccountId(accountId);
    }


    @Override
    public Transaction create(Transaction transaction) {
        // Determine transaction type from amount sign (positive = INCOME, negative = EGRESS)
        if (transaction.getAmount() != null) {
            TransactionType transactionType = transaction.getAmount().compareTo(BigDecimal.ZERO) > 0 
                                              ? TransactionType.INCOME 
                                              : TransactionType.EGRESS;
            transaction.setTransactionType(transactionType);
        }
        
        validateTransactionForCreation(transaction);
        
        // Get the associated account
        var account = accountOperationsPort.findById(transaction.getAccountId());
        if (account == null) {
            throw new ApplicationException(
                    "account_not_found",
                    String.format("Account with ID %s not found", transaction.getAccountId()),
                    HttpStatus.NOT_FOUND
            );
        }

        // Calculate new balance based on transaction type (use absolute value of amount)
        BigDecimal absoluteAmount = transaction.getAmount().abs();
        BigDecimal newBalance = calculateNewBalance(account.getCurrentBalance(), 
                                                   absoluteAmount, 
                                                   transaction.getTransactionType());
        
        // Validate that balance won't go negative (for business rule)
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new ApplicationException(
                    "insufficient_balance",
                    String.format("Insufficient balance. Current: %s, Transaction amount: %s", 
                                account.getCurrentBalance(), transaction.getAmount()),
                    HttpStatus.BAD_REQUEST
            );
        }

        // Always set transaction date to current system time (cannot be specified by user)
        transaction.setTransactionDate(LocalDateTime.now());


        transaction.setBalance(newBalance);


        Transaction savedTransaction = transactionOperationsPort.save(transaction);


        account.setCurrentBalance(newBalance);
        accountOperationsPort.save(account);

        return savedTransaction;
    }




    @Override
    public void delete(Long id) {
        Transaction originalTransaction = transactionOperationsPort.findById(id);
        if (originalTransaction == null) {
            throw new ApplicationException(
                    "transaction_not_found",
                    String.format("Transaction with ID %s not found", id),
                    HttpStatus.NOT_FOUND
            );
        }


        Transaction compensatingTransaction = createCompensatingTransaction(originalTransaction);
        

        create(compensatingTransaction);
    }


    private Transaction createCompensatingTransaction(Transaction originalTransaction) {
        String compensatingDescription;
        BigDecimal compensatingAmount;

        if (originalTransaction.getTransactionType() == TransactionType.EGRESS) {
            // Original was EGRESS (withdrawal) → create INCOME (refund)
            compensatingAmount = originalTransaction.getAmount().abs(); // Positive amount for income
            compensatingDescription = String.format("Reembolso por anulación (%s)", 
                                                   originalTransaction.getDescription() != null ? 
                                                   originalTransaction.getDescription() : "Sin descripción");
        } else {
            // Original was INCOME (deposit) → create EGRESS (cancellation charge)
            compensatingAmount = originalTransaction.getAmount().abs().negate(); // Negative amount for egress
            compensatingDescription = String.format("Cargo por anulación (%s)", 
                                                   originalTransaction.getDescription() != null ? 
                                                   originalTransaction.getDescription() : "Sin descripción");
        }

        return Transaction.builder()
                .amount(compensatingAmount)
                .description(compensatingDescription)
                .accountId(originalTransaction.getAccountId())
                .build();
    }


    private BigDecimal calculateNewBalance(BigDecimal currentBalance, BigDecimal amount, 
                                         TransactionType transactionType) {
        return switch (transactionType) {
            case INCOME -> // Income - add to balance
                    currentBalance.add(amount);
            case EGRESS -> // Egress - subtract from balance  
                    currentBalance.subtract(amount);
        };
    }




    private void validateTransactionForCreation(Transaction transaction) {
        if (transaction.getAccountId() == null) {
            throw new ApplicationException(
                    "account_id_required",
                    "Account ID is required",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (transaction.getAmount() == null || transaction.getAmount().compareTo(BigDecimal.ZERO) == 0) {
            throw new ApplicationException(
                    "invalid_amount",
                    "Transaction amount cannot be zero",
                    HttpStatus.BAD_REQUEST
            );
        }
    }


}
