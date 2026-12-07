package com.bank.model;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.bank.factory.AccountFactory;
import com.bank.factory.CheckingAccountFactory;
import com.bank.factory.SavingsAccountFactory;

import com.bank.exception.BankingException;
import com.bank.exception.InvalidAmountException;

public class AccountFactoryTest {

    private Customer customer;

    @BeforeEach
    void setUp() {

        customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );
    }

    @Test
    void testCheckingAccountFactoryCreatesCorrectType() {

        AccountFactory factory =
            new CheckingAccountFactory();

        Account account = factory.createAccount(
            "A001", customer, new BigDecimal("1000.00")
        );

        assertInstanceOf(CheckingAccount.class, account);

        assertEquals("A001", account.getAccountNumber());
        assertEquals(customer, account.getOwner());

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testSavingsAccountFactoryCreatesCorrectType() {

        AccountFactory factory =
            new SavingsAccountFactory();

        Account account = factory.createAccount(
            "S001", customer, new BigDecimal("500.00")
        );

        assertInstanceOf(SavingsAccount.class, account);

        assertEquals("S001", account.getAccountNumber());
        assertEquals(customer, account.getOwner());

        assertEquals(new BigDecimal("500.00"),
                     account.getBalance());
    }

    @Test
    void testCheckingFactoryRejectsNegativeBalance() {

        AccountFactory factory =
            new CheckingAccountFactory();

        assertThrows(InvalidAmountException.class, () ->
            factory.createAccount(
                "A001", customer, new BigDecimal("-100.00"))
        );
    }

    @Test
    void testSavingsFactoryRejectsBelowMinimumBalance() {

        AccountFactory factory =
            new SavingsAccountFactory();

        assertThrows(InvalidAmountException.class, () ->
            factory.createAccount(
                "S001", customer, new BigDecimal("50.00"))
        );
    }

    @Test
    void testCheckingFactoryRejectsNullOwner() {

        AccountFactory factory =
            new CheckingAccountFactory();

        assertThrows(BankingException.class, () ->
            factory.createAccount(
                "A001", null, new BigDecimal("1000.00"))
        );
    }

    @Test
    void testSavingsFactoryRejectsBlankAccountNumber() {

        AccountFactory factory =
            new SavingsAccountFactory();

        assertThrows(BankingException.class, () ->
            factory.createAccount(
                "   ", customer, new BigDecimal("500.00"))
        );
    }
}