package com.bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.bank.exception.BankingException;
import com.bank.exception.InvalidAmountException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.AccountFrozenException;

public abstract class Account {

    private final String accountNumber;
    private final Customer owner;
    private BigDecimal balance;
    private boolean frozen;
    private YearMonth lastInterestMonth;

    private final List<Transaction> transactions;

    public Account(String accountNumber, Customer owner,
                   BigDecimal balance) {

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BankingException(
                "Account number cannot be empty.");
        }

        if (owner == null) {
            throw new BankingException(
                "Account owner cannot be null.");
        }

        if (balance == null || balance.signum() < 0) {
            throw new InvalidAmountException(
                "Initial balance cannot be null or negative.");
        }

        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = balance;
        this.frozen = false;
        this.transactions = new ArrayList<>();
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

    public boolean isFrozen() {
        return frozen;
    }

    public void freeze() {

        if (frozen) {
            throw new AccountFrozenException(
                "Account is already frozen.");
        }

        frozen = true;
    }

    public List<Transaction> getTransactionHistory() {
        return List.copyOf(transactions);
    }

    public final void deposit(BigDecimal amount,
                              LocalDate date) {

        ensureActive();
        validateAmount(amount);
        validateDate(date);

        balance = balance.add(amount);

        recordTransaction(
            TransactionType.DEPOSIT, amount, date);
    }

    public final void withdraw(BigDecimal amount,
                               LocalDate date) {

        ensureActive();
        validateAmount(amount);
        validateDate(date);
        validateWithdrawal(amount);

        balance = balance.subtract(amount);

        recordTransaction(
            TransactionType.WITHDRAWAL, amount, date);
    }

    public final void transferTo(Account target,
                                 BigDecimal amount,
                                 LocalDate date) {

        if (target == null) {
            throw new BankingException(
                "Target account cannot be null.");
        }

        if (this == target ||
            accountNumber.equals(target.getAccountNumber())) {

            throw new BankingException(
                "Cannot transfer to the same account.");
        }

        ensureActive();
        target.ensureActive();

        validateAmount(amount);
        validateDate(date);
        validateWithdrawal(amount);

        balance = balance.subtract(amount);

        target.balance = target.balance.add(amount);

        recordTransaction(
            TransactionType.TRANSFER_OUT, amount, date);

        target.recordTransaction(
            TransactionType.TRANSFER_IN, amount, date);
    }

    public final void applyMonthlyInterest(LocalDate date) {

        ensureActive();
        validateDate(date);

        YearMonth currentMonth = YearMonth.from(date);

        if (lastInterestMonth != null &&
            !currentMonth.isAfter(lastInterestMonth)) {

            throw new BankingException(
                "Interest cannot be applied again for this month or an earlier month.");
        }

        BigDecimal interest = balance
            .multiply(getMonthlyInterestRate())
            .setScale(2, RoundingMode.HALF_UP);

        if (interest.signum() > 0) {

            balance = balance.add(interest);

            recordTransaction(
                TransactionType.INTEREST, interest, date);
        }

        lastInterestMonth = currentMonth;
    }

    protected abstract BigDecimal getMonthlyInterestRate();

    protected abstract BigDecimal getMinimumBalance();

    protected final void ensureActive() {

        if (frozen) {
            throw new AccountFrozenException(
                "Account is frozen.");
        }
    }

    protected final void validateAmount(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException(
                "Amount must be positive.");
        }
    }

    protected final void validateDate(LocalDate date) {

        if (date == null) {
            throw new BankingException(
                "Transaction date cannot be null.");
        }
    }

    private void validateWithdrawal(BigDecimal amount) {

        BigDecimal remainingBalance =
            balance.subtract(amount);

        if (remainingBalance.compareTo(getMinimumBalance()) < 0) {

            throw new InsufficientBalanceException(
                "Withdrawal violates minimum balance rule.");
        }
    }

    private void recordTransaction(TransactionType type,
                                   BigDecimal amount,
                                   LocalDate date) {

        Transaction transaction = new Transaction(
            UUID.randomUUID().toString(),
            accountNumber,
            type,
            amount,
            date
        );

        transactions.add(transaction);
    }
}