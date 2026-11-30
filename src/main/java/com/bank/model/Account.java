package com.bank.model;

import java.math.BigDecimal;

public class Account {

    private final String accountNumber;
    private final Customer owner;
    private BigDecimal balance;

    public Account(String accountNumber, Customer owner,
                   BigDecimal balance) {

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException(
                "Account number cannot be empty.");
        }

        if (owner == null) {
            throw new IllegalArgumentException(
                "Account owner cannot be null.");
        }

        if (balance == null || balance.signum() < 0) {
            throw new IllegalArgumentException(
                "Initial balance cannot be null or negative.");
        }

        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                "Deposit amount must be positive.");
        }

        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                "Withdrawal amount must be positive.");
        }

        if (amount.compareTo(balance) > 0) {
            throw new IllegalArgumentException(
                "Insufficient balance.");
        }

        balance = balance.subtract(amount);
    }
}