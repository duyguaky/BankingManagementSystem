package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.bank.exception.BankingException;
import com.bank.exception.InvalidAmountException;

public class TransactionTest {

    private final LocalDate date =
        LocalDate.of(2026, 12, 5);

    private final BigDecimal amount =
        new BigDecimal("500.00");

    @Test
    void testTransactionCreation() {

        Transaction transaction = new Transaction(
            "T001", "A001",
            TransactionType.DEPOSIT, amount, date
        );

        assertEquals("T001",
                     transaction.getTransactionId());

        assertEquals("A001",
                     transaction.getAccountNumber());

        assertEquals(TransactionType.DEPOSIT,
                     transaction.getType());

        assertEquals(amount, transaction.getAmount());
        assertEquals(date, transaction.getDate());
    }

    @Test
    void testNullTransactionId() {
        assertThrows(BankingException.class, () ->
            new Transaction(null, "A001",
                TransactionType.DEPOSIT, amount, date)
        );
    }

    @Test
    void testBlankTransactionId() {
        assertThrows(BankingException.class, () ->
            new Transaction("   ", "A001",
                TransactionType.DEPOSIT, amount, date)
        );
    }

    @Test
    void testNullAccountNumber() {
        assertThrows(BankingException.class, () ->
            new Transaction("T001", null,
                TransactionType.DEPOSIT, amount, date)
        );
    }

    @Test
    void testBlankAccountNumber() {
        assertThrows(BankingException.class, () ->
            new Transaction("T001", "   ",
                TransactionType.DEPOSIT, amount, date)
        );
    }

    @Test
    void testNullTransactionType() {
        assertThrows(BankingException.class, () ->
            new Transaction("T001", "A001",
                null, amount, date)
        );
    }

    @Test
    void testNullAmount() {
        assertThrows(InvalidAmountException.class, () ->
            new Transaction("T001", "A001",
                TransactionType.DEPOSIT, null, date)
        );
    }

    @Test
    void testNegativeAmount() {
        assertThrows(InvalidAmountException.class, () ->
            new Transaction("T001", "A001",
                TransactionType.DEPOSIT,
                new BigDecimal("-100.00"), date)
        );
    }

    @Test
    void testZeroAmount() {
        assertThrows(InvalidAmountException.class, () ->
            new Transaction("T001", "A001",
                TransactionType.DEPOSIT,
                BigDecimal.ZERO, date)
        );
    }

    @Test
    void testNullDate() {
        assertThrows(BankingException.class, () ->
            new Transaction("T001", "A001",
                TransactionType.DEPOSIT, amount, null)
        );
    }
}