package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.bank.exception.BankingException;
import com.bank.exception.InvalidAmountException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.AccountFrozenException;

public class TransferTest {

    private Account source;
    private Account target;
    private Customer customer;

    private final LocalDate date =
        LocalDate.of(2026, 12, 7);

    @BeforeEach
    void setUp() {

        customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        source = new CheckingAccount(
            "A001", customer, new BigDecimal("1000.00")
        );

        target = new SavingsAccount(
            "A002", customer, new BigDecimal("500.00")
        );
    }

    @Test
    void testSuccessfulTransfer() {

        source.transferTo(
            target, new BigDecimal("300.00"), date
        );

        assertEquals(new BigDecimal("700.00"),
                     source.getBalance());

        assertEquals(new BigDecimal("800.00"),
                     target.getBalance());
    }

    @Test
    void testTransferPreservesTotalBalance() {

        BigDecimal totalBefore =
            source.getBalance().add(target.getBalance());

        source.transferTo(
            target, new BigDecimal("300.00"), date
        );

        BigDecimal totalAfter =
            source.getBalance().add(target.getBalance());

        assertEquals(totalBefore, totalAfter);
    }

    @Test
    void testTransferOutTransaction() {

        source.transferTo(
            target, new BigDecimal("300.00"), date
        );

        Transaction transaction =
            source.getTransactionHistory().get(0);

        assertEquals(TransactionType.TRANSFER_OUT,
                     transaction.getType());

        assertEquals(new BigDecimal("300.00"),
                     transaction.getAmount());

        assertEquals(date, transaction.getDate());

        assertEquals("A001",
                     transaction.getAccountNumber());

        assertEquals(1,
                     source.getTransactionHistory().size());
    }

    @Test
    void testTransferInTransaction() {

        source.transferTo(
            target, new BigDecimal("300.00"), date
        );

        Transaction transaction =
            target.getTransactionHistory().get(0);

        assertEquals(TransactionType.TRANSFER_IN,
                     transaction.getType());

        assertEquals(new BigDecimal("300.00"),
                     transaction.getAmount());

        assertEquals(date, transaction.getDate());

        assertEquals("A002",
                     transaction.getAccountNumber());

        assertEquals(1,
                     target.getTransactionHistory().size());
    }

    @Test
    void testTransferWithInsufficientBalance() {

        assertThrows(InsufficientBalanceException.class, () ->
            source.transferTo(
                target, new BigDecimal("1500.00"), date)
        );

        assertUnchangedAccounts();
    }

    @Test
    void testTransferWithNegativeAmount() {

        assertThrows(InvalidAmountException.class, () ->
            source.transferTo(
                target, new BigDecimal("-100.00"), date)
        );

        assertUnchangedAccounts();
    }

    @Test
    void testTransferWithZeroAmount() {

        assertThrows(InvalidAmountException.class, () ->
            source.transferTo(
                target, BigDecimal.ZERO, date)
        );

        assertUnchangedAccounts();
    }

    @Test
    void testTransferWithNullAmount() {

        assertThrows(InvalidAmountException.class, () ->
            source.transferTo(target, null, date)
        );

        assertUnchangedAccounts();
    }

    @Test
    void testTransferWithNullTarget() {

        assertThrows(BankingException.class, () ->
            source.transferTo(
                null, new BigDecimal("100.00"), date)
        );

        assertUnchangedAccounts();
    }

    @Test
    void testTransferToSameAccount() {

        assertThrows(BankingException.class, () ->
            source.transferTo(
                source, new BigDecimal("100.00"), date)
        );

        assertUnchangedAccounts();
    }

    @Test
    void testTransferToAccountWithSameNumber() {

        Account duplicate = new CheckingAccount(
            "A001", customer, new BigDecimal("500.00")
        );

        assertThrows(BankingException.class, () ->
            source.transferTo(
                duplicate, new BigDecimal("100.00"), date)
        );

        assertUnchangedAccounts();

        assertEquals(new BigDecimal("500.00"),
                     duplicate.getBalance());

        assertTrue(
            duplicate.getTransactionHistory().isEmpty()
        );
    }

    @Test
    void testTransferFromFrozenAccount() {

        source.freeze();

        assertThrows(AccountFrozenException.class, () ->
            source.transferTo(
                target, new BigDecimal("100.00"), date)
        );

        assertUnchangedAccounts();
    }

    @Test
    void testTransferToFrozenAccount() {

        target.freeze();

        assertThrows(AccountFrozenException.class, () ->
            source.transferTo(
                target, new BigDecimal("100.00"), date)
        );

        assertUnchangedAccounts();
    }

    @Test
    void testTransferWithNullDate() {

        assertThrows(BankingException.class, () ->
            source.transferTo(
                target, new BigDecimal("100.00"), null)
        );

        assertUnchangedAccounts();
    }

    @Test
    void testSavingsTransferBelowMinimumBalance() {

        assertThrows(InsufficientBalanceException.class, () ->
            target.transferTo(
                source, new BigDecimal("450.00"), date)
        );

        assertUnchangedAccounts();
    }

    @Test
    void testSavingsTransferLeavingMinimumBalance() {

        target.transferTo(
            source, new BigDecimal("400.00"), date
        );

        assertEquals(new BigDecimal("100.00"),
                     target.getBalance());

        assertEquals(new BigDecimal("1400.00"),
                     source.getBalance());
    }

    private void assertUnchangedAccounts() {

        assertEquals(new BigDecimal("1000.00"),
                     source.getBalance());

        assertEquals(new BigDecimal("500.00"),
                     target.getBalance());

        assertTrue(
            source.getTransactionHistory().isEmpty()
        );

        assertTrue(
            target.getTransactionHistory().isEmpty()
        );
    }
}