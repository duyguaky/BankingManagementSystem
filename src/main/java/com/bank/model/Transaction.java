package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.bank.exception.BankingException;
import com.bank.exception.InvalidAmountException;

public final class Transaction {

    private final String transactionId;
    private final String accountNumber;
    private final TransactionType type;
    private final BigDecimal amount;
    private final LocalDate date;

    public Transaction(String transactionId,
                       String accountNumber,
                       TransactionType type,
                       BigDecimal amount,
                       LocalDate date) {

        if (transactionId == null || transactionId.isBlank()) {
            throw new BankingException(
                "Transaction ID cannot be empty.");
        }

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BankingException(
                "Account number cannot be empty.");
        }

        if (type == null) {
            throw new BankingException(
                "Transaction type cannot be null.");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException(
                "Transaction amount must be positive.");
        }

        if (date == null) {
            throw new BankingException(
                "Transaction date cannot be null.");
        }

        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.date = date;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }
}