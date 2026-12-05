package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.bank.exception.BankingException;
import com.bank.exception.AccountFrozenException;

public class CheckingAccountTest {

    private Customer customer;
    private CheckingAccount account;

    private final LocalDate date =
        LocalDate.of(2026, 12, 5);

    @BeforeEach
    void setUp() {

        customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        account = new CheckingAccount(
            "A001", customer, new BigDecimal("1000.00")
        );
    }

    @Test
    void testMonthlyInterest() {

        account.applyMonthlyInterest(date);

        assertEquals(new BigDecimal("1005.00"),
                     account.getBalance());
    }

    @Test
    void testInterestTransactionRecorded() {

        account.applyMonthlyInterest(date);

        Transaction transaction =
            account.getTransactionHistory().get(0);

        assertEquals(TransactionType.INTEREST,
                     transaction.getType());

        assertEquals(new BigDecimal("5.00"),
                     transaction.getAmount());

        assertEquals(date, transaction.getDate());

        assertEquals(1,
                     account.getTransactionHistory().size());
    }

    @Test
    void testInterestCannotBeAppliedTwiceInSameMonth() {

        account.applyMonthlyInterest(date);

        assertThrows(BankingException.class, () ->
            account.applyMonthlyInterest(
                date.plusDays(10))
        );

        assertEquals(new BigDecimal("1005.00"),
                     account.getBalance());

        assertEquals(1,
                     account.getTransactionHistory().size());
    }

    @Test
    void testInterestCanBeAppliedNextMonth() {

        account.applyMonthlyInterest(date);

        account.applyMonthlyInterest(
            date.plusMonths(1)
        );

        assertEquals(new BigDecimal("1010.03"),
                     account.getBalance());
    }

    @Test
    void testInterestCannotBeAppliedForEarlierMonth() {

        account.applyMonthlyInterest(date);

        assertThrows(BankingException.class, () ->
            account.applyMonthlyInterest(
                date.minusMonths(1))
        );
    }

    @Test
    void testInterestOnFrozenAccount() {

        account.freeze();

        assertThrows(AccountFrozenException.class, () ->
            account.applyMonthlyInterest(date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());

        assertTrue(
            account.getTransactionHistory().isEmpty()
        );
    }

    @Test
    void testInterestWithNullDate() {

        assertThrows(BankingException.class, () ->
            account.applyMonthlyInterest(null)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testInterestOnZeroBalance() {

        CheckingAccount emptyAccount =
            new CheckingAccount(
                "A002", customer, BigDecimal.ZERO
            );

        emptyAccount.applyMonthlyInterest(date);

        assertEquals(BigDecimal.ZERO,
                     emptyAccount.getBalance());

        assertTrue(
            emptyAccount.getTransactionHistory().isEmpty()
        );
    }

    @Test
    void testInterestRounding() {

        CheckingAccount smallAccount =
            new CheckingAccount(
                "A003", customer,
                new BigDecimal("1.00")
            );

        smallAccount.applyMonthlyInterest(date);

        assertEquals(new BigDecimal("1.01"),
                     smallAccount.getBalance());
    }
}