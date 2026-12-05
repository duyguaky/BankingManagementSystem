package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.bank.exception.InvalidAmountException;
import com.bank.exception.InsufficientBalanceException;

public class SavingsAccountTest {

    private Customer customer;
    private SavingsAccount account;

    private final LocalDate date =
        LocalDate.of(2026, 12, 5);

    @BeforeEach
    void setUp() {

        customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        account = new SavingsAccount(
            "S001", customer, new BigDecimal("1000.00")
        );
    }

    @Test
    void testSavingsAccountCreation() {

        assertEquals("S001", account.getAccountNumber());

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testInitialBalanceBelowMinimum() {

        assertThrows(InvalidAmountException.class, () ->
            new SavingsAccount(
                "S002", customer,
                new BigDecimal("99.00")
            )
        );
    }

    @Test
    void testInitialBalanceEqualToMinimum() {

        SavingsAccount minimumAccount =
            new SavingsAccount(
                "S002", customer,
                new BigDecimal("100.00")
            );

        assertEquals(new BigDecimal("100.00"),
                     minimumAccount.getBalance());
    }

    @Test
    void testSavingsAccountDeposit() {

        account.deposit(new BigDecimal("500.00"), date);

        assertEquals(new BigDecimal("1500.00"),
                     account.getBalance());
    }

    @Test
    void testValidWithdrawal() {

        account.withdraw(new BigDecimal("500.00"), date);

        assertEquals(new BigDecimal("500.00"),
                     account.getBalance());
    }

    @Test
    void testWithdrawalLeavingMinimumBalance() {

        account.withdraw(new BigDecimal("900.00"), date);

        assertEquals(new BigDecimal("100.00"),
                     account.getBalance());
    }

    @Test
    void testWithdrawalBelowMinimumBalance() {

        assertThrows(InsufficientBalanceException.class, () ->
            account.withdraw(
                new BigDecimal("950.00"), date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());

        assertTrue(
            account.getTransactionHistory().isEmpty()
        );
    }

    @Test
    void testWithdrawEntireBalanceNotAllowed() {

        assertThrows(InsufficientBalanceException.class, () ->
            account.withdraw(
                new BigDecimal("1000.00"), date)
        );
    }

    @Test
    void testSavingsAccountMonthlyInterest() {

        account.applyMonthlyInterest(date);

        assertEquals(new BigDecimal("1020.00"),
                     account.getBalance());
    }

    @Test
    void testSavingsAccountInterestTransaction() {

        account.applyMonthlyInterest(date);

        Transaction transaction =
            account.getTransactionHistory().get(0);

        assertEquals(TransactionType.INTEREST,
                     transaction.getType());

        assertEquals(new BigDecimal("20.00"),
                     transaction.getAmount());
    }
}