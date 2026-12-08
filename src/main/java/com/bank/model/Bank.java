package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.bank.exception.BankingException;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.DuplicateAccountException;
import com.bank.factory.AccountFactory;

public class Bank {

    private final String name;
    private final Map<String, Account> accounts;

    public Bank(String name) {

        if (name == null || name.isBlank()) {
            throw new BankingException(
                "Bank name cannot be empty.");
        }

        this.name = name;
        this.accounts = new LinkedHashMap<>();
    }

    public String getName() {
        return name;
    }

    public Account openAccount(AccountFactory factory,
                               String accountNumber,
                               Customer owner,
                               BigDecimal initialBalance) {

        if (factory == null) {
            throw new BankingException(
                "Account factory cannot be null.");
        }

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BankingException(
                "Account number cannot be empty.");
        }

        if (accounts.containsKey(accountNumber)) {
            throw new DuplicateAccountException(
                "Account number already exists: " + accountNumber);
        }

        Account account = factory.createAccount(
            accountNumber, owner, initialBalance
        );

        if (account == null ||
            !accountNumber.equals(account.getAccountNumber())) {

            throw new BankingException(
                "Factory returned an invalid account.");
        }

        accounts.put(accountNumber, account);

        return account;
    }

    public Account findAccount(String accountNumber) {

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BankingException(
                "Account number cannot be empty.");
        }

        Account account = accounts.get(accountNumber);

        if (account == null) {
            throw new AccountNotFoundException(
                "Account not found: " + accountNumber);
        }

        return account;
    }

    public List<Account> getAccounts() {
        return List.copyOf(accounts.values());
    }

    public void deposit(String accountNumber,
                        BigDecimal amount,
                        LocalDate date) {

        findAccount(accountNumber).deposit(amount, date);
    }

    public void withdraw(String accountNumber,
                         BigDecimal amount,
                         LocalDate date) {

        findAccount(accountNumber).withdraw(amount, date);
    }

    public void transfer(String sourceAccountNumber,
                         String targetAccountNumber,
                         BigDecimal amount,
                         LocalDate date) {

        Account source = findAccount(sourceAccountNumber);
        Account target = findAccount(targetAccountNumber);

        source.transferTo(target, amount, date);
    }

    public void freezeAccount(String accountNumber) {

        findAccount(accountNumber).freeze();
    }

    public void applyMonthlyInterest(String accountNumber,
                                     LocalDate date) {

        findAccount(accountNumber).applyMonthlyInterest(date);
    }

    public List<Transaction> getTransactionHistory(
                            String accountNumber) {

        return findAccount(accountNumber)
            .getTransactionHistory();
    }
}