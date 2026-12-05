package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.bank.exception.BankingException;
import com.bank.exception.InvalidAmountException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.AccountFrozenException;

public class AccountTest {

    private Customer customer;
    private Account account;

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
    void testAccountCreation() {
        assertEquals("A001", account.getAccountNumber());
        assertEquals(customer, account.getOwner());
        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testDeposit() {
        account.deposit(new BigDecimal("500.00"), date);

        assertEquals(new BigDecimal("1500.00"),
                     account.getBalance());
    }

    @Test
    void testWithdraw() {
        account.withdraw(new BigDecimal("300.00"), date);

        assertEquals(new BigDecimal("700.00"),
                     account.getBalance());
    }

    @Test
    void testInsufficientBalance() {
        assertThrows(InsufficientBalanceException.class, () ->
            account.withdraw(new BigDecimal("1500.00"), date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testNegativeDeposit() {
        assertThrows(InvalidAmountException.class, () ->
            account.deposit(new BigDecimal("-200.00"), date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testZeroDeposit() {
        assertThrows(InvalidAmountException.class, () ->
            account.deposit(BigDecimal.ZERO, date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testNegativeWithdrawal() {
        assertThrows(InvalidAmountException.class, () ->
            account.withdraw(new BigDecimal("-200.00"), date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testZeroWithdrawal() {
        assertThrows(InvalidAmountException.class, () ->
            account.withdraw(BigDecimal.ZERO, date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testInvalidAccountNumber() {
        assertThrows(BankingException.class, () ->
            new CheckingAccount("", customer,
                new BigDecimal("1000.00"))
        );
    }

    @Test
    void testNullOwner() {
        assertThrows(BankingException.class, () ->
            new CheckingAccount("A001", null,
                new BigDecimal("1000.00"))
        );
    }

    @Test
    void testNegativeInitialBalance() {
        assertThrows(InvalidAmountException.class, () ->
            new CheckingAccount("A001", customer,
                new BigDecimal("-500.00"))
        );
    }

    @Test
    void testNullAccountNumber() {
        assertThrows(BankingException.class, () ->
            new CheckingAccount(null, customer,
                new BigDecimal("1000.00"))
        );
    }

    @Test
    void testNullInitialBalance() {
        assertThrows(InvalidAmountException.class, () ->
            new CheckingAccount("A001", customer, null)
        );
    }

    @Test
    void testNullDeposit() {
        assertThrows(InvalidAmountException.class, () ->
            account.deposit(null, date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testNullWithdrawal() {
        assertThrows(InvalidAmountException.class, () ->
            account.withdraw(null, date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testZeroInitialBalance() {
        Account emptyAccount = new CheckingAccount(
            "A002", customer, BigDecimal.ZERO
        );

        assertEquals(BigDecimal.ZERO,
                     emptyAccount.getBalance());
    }

    @Test
    void testWithdrawEntireBalance() {
        account.withdraw(new BigDecimal("1000.00"), date);

        assertEquals(new BigDecimal("0.00"),
                     account.getBalance());
    }

    @Test
    void testBlankAccountNumber() {
        assertThrows(BankingException.class, () ->
            new CheckingAccount("   ", customer,
                new BigDecimal("1000.00"))
        );
    }

    @Test
    void testAccountInitiallyActive() {
        assertFalse(account.isFrozen());
    }

    @Test
    void testFreezeAccount() {
        account.freeze();

        assertTrue(account.isFrozen());
    }

    @Test
    void testFreezeAlreadyFrozenAccount() {
        account.freeze();

        assertThrows(AccountFrozenException.class, () ->
            account.freeze()
        );
    }

    @Test
    void testDepositToFrozenAccount() {
        account.freeze();

        assertThrows(AccountFrozenException.class, () ->
            account.deposit(new BigDecimal("100.00"), date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());

        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    void testWithdrawFromFrozenAccount() {
        account.freeze();

        assertThrows(AccountFrozenException.class, () ->
            account.withdraw(new BigDecimal("100.00"), date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());

        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    void testDepositWithNullDate() {
        assertThrows(BankingException.class, () ->
            account.deposit(new BigDecimal("100.00"), null)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());

        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    void testWithdrawalWithNullDate() {
        assertThrows(BankingException.class, () ->
            account.withdraw(new BigDecimal("100.00"), null)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());

        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    void testInitiallyEmptyTransactionHistory() {
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    void testDepositTransactionHistory() {
        account.deposit(new BigDecimal("500.00"), date);

        List<Transaction> history =
            account.getTransactionHistory();

        assertEquals(1, history.size());

        Transaction transaction = history.get(0);

        assertEquals(TransactionType.DEPOSIT,
                     transaction.getType());

        assertEquals(new BigDecimal("500.00"),
                     transaction.getAmount());

        assertEquals(date, transaction.getDate());
        assertEquals("A001", transaction.getAccountNumber());
        assertNotNull(transaction.getTransactionId());
    }

    @Test
    void testWithdrawalTransactionHistory() {
        account.withdraw(new BigDecimal("300.00"), date);

        List<Transaction> history =
            account.getTransactionHistory();

        assertEquals(1, history.size());

        Transaction transaction = history.get(0);

        assertEquals(TransactionType.WITHDRAWAL,
                     transaction.getType());

        assertEquals(new BigDecimal("300.00"),
                     transaction.getAmount());

        assertEquals(date, transaction.getDate());
    }

    @Test
    void testMultipleTransactions() {
        account.deposit(new BigDecimal("500.00"), date);
        account.withdraw(new BigDecimal("200.00"), date);

        List<Transaction> history =
            account.getTransactionHistory();

        assertEquals(2, history.size());

        assertEquals(TransactionType.DEPOSIT,
                     history.get(0).getType());

        assertEquals(TransactionType.WITHDRAWAL,
                     history.get(1).getType());

        assertEquals(new BigDecimal("1300.00"),
                     account.getBalance());
    }

    @Test
    void testTransactionHistoryCannotBeModified() {
        account.deposit(new BigDecimal("100.00"), date);

        List<Transaction> history =
            account.getTransactionHistory();

        assertThrows(UnsupportedOperationException.class, () ->
            history.clear()
        );

        assertEquals(1,
                     account.getTransactionHistory().size());
    }

    @Test
    void testFailedTransactionIsNotRecorded() {
        assertThrows(InsufficientBalanceException.class, () ->
            account.withdraw(new BigDecimal("2000.00"), date)
        );

        assertTrue(account.getTransactionHistory().isEmpty());
    }
}