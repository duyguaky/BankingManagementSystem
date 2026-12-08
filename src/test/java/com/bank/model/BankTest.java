package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.bank.factory.AccountFactory;
import com.bank.factory.CheckingAccountFactory;
import com.bank.factory.SavingsAccountFactory;

import com.bank.exception.BankingException;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.DuplicateAccountException;
import com.bank.exception.InvalidAmountException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.AccountFrozenException;

public class BankTest {

    private Bank bank;
    private Customer customer;

    private AccountFactory checkingFactory;
    private AccountFactory savingsFactory;

    private final LocalDate date =
        LocalDate.of(2026, 12, 7);

    @BeforeEach
    void setUp() {

        bank = new Bank("Test Bank");

        customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );

        checkingFactory = new CheckingAccountFactory();
        savingsFactory = new SavingsAccountFactory();
    }

    private Account openCheckingAccount() {

        return bank.openAccount(
            checkingFactory,
            "A001",
            customer,
            new BigDecimal("1000.00")
        );
    }

    private Account openSavingsAccount() {

        return bank.openAccount(
            savingsFactory,
            "S001",
            customer,
            new BigDecimal("500.00")
        );
    }

    @Test
    void testBankCreation() {

        assertEquals("Test Bank", bank.getName());
    }

    @Test
    void testBankWithNullName() {

        assertThrows(BankingException.class, () ->
            new Bank(null)
        );
    }

    @Test
    void testBankWithBlankName() {

        assertThrows(BankingException.class, () ->
            new Bank("   ")
        );
    }

    @Test
    void testOpenCheckingAccount() {

        Account account = openCheckingAccount();

        assertInstanceOf(CheckingAccount.class, account);
        assertSame(account, bank.findAccount("A001"));
    }

    @Test
    void testOpenSavingsAccount() {

        Account account = openSavingsAccount();

        assertInstanceOf(SavingsAccount.class, account);
        assertSame(account, bank.findAccount("S001"));
    }

    @Test
    void testDuplicateAccountNumber() {

        openCheckingAccount();

        assertThrows(DuplicateAccountException.class, () ->
            openCheckingAccount()
        );

        assertEquals(1, bank.getAccounts().size());
    }

    @Test
    void testOpenAccountWithNullFactory() {

        assertThrows(BankingException.class, () ->
            bank.openAccount(
                null, "A001", customer,
                new BigDecimal("1000.00"))
        );

        assertTrue(bank.getAccounts().isEmpty());
    }

    @Test
    void testOpenAccountWithNullNumber() {

        assertThrows(BankingException.class, () ->
            bank.openAccount(
                checkingFactory, null, customer,
                new BigDecimal("1000.00"))
        );

        assertTrue(bank.getAccounts().isEmpty());
    }

    @Test
    void testOpenAccountWithBlankNumber() {

        assertThrows(BankingException.class, () ->
            bank.openAccount(
                checkingFactory, "   ", customer,
                new BigDecimal("1000.00"))
        );

        assertTrue(bank.getAccounts().isEmpty());
    }

    @Test
    void testOpenAccountWithInvalidBalance() {

        assertThrows(InvalidAmountException.class, () ->
            bank.openAccount(
                savingsFactory, "S001", customer,
                new BigDecimal("50.00"))
        );

        assertTrue(bank.getAccounts().isEmpty());
    }

    @Test
    void testOpenAccountWithNullOwner() {

        assertThrows(BankingException.class, () ->
            bank.openAccount(
                checkingFactory, "A001", null,
                new BigDecimal("1000.00"))
        );

        assertTrue(bank.getAccounts().isEmpty());
    }

    @Test
    void testFactoryReturningNullAccount() {

        AccountFactory invalidFactory =
            (number, owner, balance) -> null;

        assertThrows(BankingException.class, () ->
            bank.openAccount(
                invalidFactory, "A001", customer,
                new BigDecimal("1000.00"))
        );

        assertTrue(bank.getAccounts().isEmpty());
    }

    @Test
    void testFactoryReturningWrongAccountNumber() {

        AccountFactory invalidFactory =
            (number, owner, balance) ->
                new CheckingAccount(
                    "WRONG", owner, balance);

        assertThrows(BankingException.class, () ->
            bank.openAccount(
                invalidFactory, "A001", customer,
                new BigDecimal("1000.00"))
        );

        assertTrue(bank.getAccounts().isEmpty());
    }

    @Test
    void testFindExistingAccount() {

        Account account = openCheckingAccount();

        assertSame(account, bank.findAccount("A001"));
    }

    @Test
    void testFindNonExistingAccount() {

        assertThrows(AccountNotFoundException.class, () ->
            bank.findAccount("UNKNOWN")
        );
    }

    @Test
    void testFindAccountWithNullNumber() {

        assertThrows(BankingException.class, () ->
            bank.findAccount(null)
        );
    }

    @Test
    void testFindAccountWithBlankNumber() {

        assertThrows(BankingException.class, () ->
            bank.findAccount("   ")
        );
    }

    @Test
    void testInitiallyEmptyAccountList() {

        assertTrue(bank.getAccounts().isEmpty());
    }

    @Test
    void testGetAccounts() {

        Account checking = openCheckingAccount();
        Account savings = openSavingsAccount();

        List<Account> accounts = bank.getAccounts();

        assertEquals(2, accounts.size());
        assertTrue(accounts.contains(checking));
        assertTrue(accounts.contains(savings));
    }

    @Test
    void testAccountListCannotBeModified() {

        openCheckingAccount();

        List<Account> accounts = bank.getAccounts();

        assertThrows(UnsupportedOperationException.class, () ->
            accounts.clear()
        );

        assertEquals(1, bank.getAccounts().size());
    }

    @Test
    void testBankDeposit() {

        Account account = openCheckingAccount();

        bank.deposit(
            "A001", new BigDecimal("500.00"), date
        );

        assertEquals(new BigDecimal("1500.00"),
                     account.getBalance());
    }

    @Test
    void testBankDepositToUnknownAccount() {

        assertThrows(AccountNotFoundException.class, () ->
            bank.deposit(
                "UNKNOWN", new BigDecimal("100.00"), date)
        );
    }

    @Test
    void testBankDepositWithInvalidAmount() {

        Account account = openCheckingAccount();

        assertThrows(InvalidAmountException.class, () ->
            bank.deposit("A001", BigDecimal.ZERO, date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testBankWithdraw() {

        Account account = openCheckingAccount();

        bank.withdraw(
            "A001", new BigDecimal("300.00"), date
        );

        assertEquals(new BigDecimal("700.00"),
                     account.getBalance());
    }

    @Test
    void testBankWithdrawFromUnknownAccount() {

        assertThrows(AccountNotFoundException.class, () ->
            bank.withdraw(
                "UNKNOWN", new BigDecimal("100.00"), date)
        );
    }

    @Test
    void testBankWithdrawWithInsufficientBalance() {

        Account account = openCheckingAccount();

        assertThrows(InsufficientBalanceException.class, () ->
            bank.withdraw(
                "A001", new BigDecimal("2000.00"), date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     account.getBalance());
    }

    @Test
    void testBankTransfer() {

        Account source = openCheckingAccount();
        Account target = openSavingsAccount();

        bank.transfer(
            "A001", "S001",
            new BigDecimal("300.00"), date
        );

        assertEquals(new BigDecimal("700.00"),
                     source.getBalance());

        assertEquals(new BigDecimal("800.00"),
                     target.getBalance());
    }

    @Test
    void testBankTransferFromUnknownAccount() {

        Account target = openSavingsAccount();

        assertThrows(AccountNotFoundException.class, () ->
            bank.transfer(
                "UNKNOWN", "S001",
                new BigDecimal("100.00"), date)
        );

        assertEquals(new BigDecimal("500.00"),
                     target.getBalance());
    }

    @Test
    void testBankTransferToUnknownAccount() {

        Account source = openCheckingAccount();

        assertThrows(AccountNotFoundException.class, () ->
            bank.transfer(
                "A001", "UNKNOWN",
                new BigDecimal("100.00"), date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     source.getBalance());

        assertTrue(
            source.getTransactionHistory().isEmpty()
        );
    }

    @Test
    void testBankTransferWithInsufficientBalance() {

        Account source = openCheckingAccount();
        Account target = openSavingsAccount();

        assertThrows(InsufficientBalanceException.class, () ->
            bank.transfer(
                "A001", "S001",
                new BigDecimal("2000.00"), date)
        );

        assertEquals(new BigDecimal("1000.00"),
                     source.getBalance());

        assertEquals(new BigDecimal("500.00"),
                     target.getBalance());
    }

    @Test
    void testBankFreezeAccount() {

        Account account = openCheckingAccount();

        bank.freezeAccount("A001");

        assertTrue(account.isFrozen());
    }

    @Test
    void testBankFreezeUnknownAccount() {

        assertThrows(AccountNotFoundException.class, () ->
            bank.freezeAccount("UNKNOWN")
        );
    }

    @Test
    void testBankFreezeAlreadyFrozenAccount() {

        openCheckingAccount();

        bank.freezeAccount("A001");

        assertThrows(AccountFrozenException.class, () ->
            bank.freezeAccount("A001")
        );
    }

    @Test
    void testBankApplyMonthlyInterest() {

        Account account = openSavingsAccount();

        bank.applyMonthlyInterest("S001", date);

        assertEquals(new BigDecimal("510.00"),
                     account.getBalance());
    }

    @Test
    void testBankInterestForUnknownAccount() {

        assertThrows(AccountNotFoundException.class, () ->
            bank.applyMonthlyInterest("UNKNOWN", date)
        );
    }

    @Test
    void testBankDuplicateMonthlyInterest() {

        Account account = openSavingsAccount();

        bank.applyMonthlyInterest("S001", date);

        assertThrows(BankingException.class, () ->
            bank.applyMonthlyInterest("S001", date)
        );

        assertEquals(new BigDecimal("510.00"),
                     account.getBalance());
    }

    @Test
    void testBankGetTransactionHistory() {

        openCheckingAccount();

        bank.deposit(
            "A001", new BigDecimal("100.00"), date
        );

        List<Transaction> history =
            bank.getTransactionHistory("A001");

        assertEquals(1, history.size());

        assertEquals(TransactionType.DEPOSIT,
                     history.get(0).getType());

        assertEquals(new BigDecimal("100.00"),
                     history.get(0).getAmount());
    }

    @Test
    void testBankGetEmptyTransactionHistory() {

        openCheckingAccount();

        assertTrue(
            bank.getTransactionHistory("A001").isEmpty()
        );
    }

    @Test
    void testBankHistoryForUnknownAccount() {

        assertThrows(AccountNotFoundException.class, () ->
            bank.getTransactionHistory("UNKNOWN")
        );
    }

    @Test
    void testBankDepositToFrozenAccount() {
        Account account = openCheckingAccount();
        bank.freezeAccount("A001");
        assertThrows(AccountFrozenException.class, () ->
            bank.deposit("A001", new BigDecimal("100.00"), date));
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
    }

    @Test
    void testBankWithdrawFromFrozenAccount() {
        Account account = openCheckingAccount();
        bank.freezeAccount("A001");
        assertThrows(AccountFrozenException.class, () ->
            bank.withdraw("A001", new BigDecimal("100.00"), date));
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
    }

    @Test
    void testBankTransferToSameAccount() {
        Account account = openCheckingAccount();
        assertThrows(BankingException.class, () ->
            bank.transfer("A001", "A001", new BigDecimal("100.00"), date));
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
    }

    @Test
    void testBankInterestForFrozenAccount() {
        Account account = openSavingsAccount();
        bank.freezeAccount("S001");
        assertThrows(AccountFrozenException.class, () ->
            bank.applyMonthlyInterest("S001", date));
        assertEquals(new BigDecimal("500.00"), account.getBalance());
    }

    @Test
    void testBankInterestWithNullDate() {
        Account account = openSavingsAccount();
        assertThrows(BankingException.class, () ->
            bank.applyMonthlyInterest("S001", null));
        assertEquals(new BigDecimal("500.00"), account.getBalance());
    }

    @Test
    void testBankHistoryCannotBeModified() {
        openCheckingAccount();
        bank.deposit("A001", new BigDecimal("100.00"), date);
        List<Transaction> history = bank.getTransactionHistory("A001");
        assertThrows(UnsupportedOperationException.class, () -> history.clear());
        assertEquals(1, bank.getTransactionHistory("A001").size());
    }
}
