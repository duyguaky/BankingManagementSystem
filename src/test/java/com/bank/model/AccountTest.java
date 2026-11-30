package com.bank.model;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountTest {

    @Test
    void testAccountCreation() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        assertEquals("A001", account.getAccountNumber());
        assertEquals(customer, account.getOwner());
        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testDeposit() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        account.deposit(new BigDecimal("500.00"));

        assertEquals(new BigDecimal("1500.00"),
                     account.getBalance());
    }

    @Test
    void testWithdraw() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        account.withdraw(new BigDecimal("300.00"));

        assertEquals(new BigDecimal("700.00"),
                     account.getBalance());
    }

    @Test
    void testInsufficientBalance() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        assertThrows(IllegalArgumentException.class, () -> {
            account.withdraw(new BigDecimal("1500.00"));
        });

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testNegativeDeposit() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        assertThrows(IllegalArgumentException.class, () -> {
            account.deposit(new BigDecimal("-200.00"));
        });

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testZeroDeposit() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        assertThrows(IllegalArgumentException.class, () -> {
            account.deposit(BigDecimal.ZERO);
        });

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testNegativeWithdrawal() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        assertThrows(IllegalArgumentException.class, () -> {
            account.withdraw(new BigDecimal("-200.00"));
        });

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testZeroWithdrawal() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        assertThrows(IllegalArgumentException.class, () -> {
            account.withdraw(BigDecimal.ZERO);
        });

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }
        @Test
    void testInvalidAccountNumber() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new Account("", customer,
                        new BigDecimal("1000.00"));
        });
    }

    @Test
    void testNullOwner() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Account("A001", null,
                        new BigDecimal("1000.00"));
        });
    }

    @Test
    void testNegativeInitialBalance() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new Account("A001", customer,
                        new BigDecimal("-500.00"));
        });
    }
        @Test
    void testNullAccountNumber() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new Account(null, customer,
                        new BigDecimal("1000.00"));
        });
    }

    @Test
    void testNullInitialBalance() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new Account("A001", customer, null);
        });
    }

    @Test
    void testNullDeposit() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        assertThrows(IllegalArgumentException.class, () -> {
            account.deposit(null);
        });

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testNullWithdrawal() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        assertThrows(IllegalArgumentException.class, () -> {
            account.withdraw(null);
        });

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }
        @Test
    void testZeroInitialBalance() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, BigDecimal.ZERO
        );

        assertEquals(BigDecimal.ZERO,
                     account.getBalance());
    }

    @Test
    void testWithdrawEntireBalance() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        Account account = new Account(
            "A001", customer, new BigDecimal("1000.00")
        );

        account.withdraw(new BigDecimal("1000.00"));

        assertEquals(new BigDecimal("0.00"),
                     account.getBalance());
    }

    @Test
    void testBlankAccountNumber() {
        Customer customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new Account("   ", customer,
                        new BigDecimal("1000.00"));
        });
    }
}