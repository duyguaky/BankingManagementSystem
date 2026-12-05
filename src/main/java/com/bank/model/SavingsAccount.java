package com.bank.model;

import java.math.BigDecimal;
import com.bank.exception.InvalidAmountException;

public class SavingsAccount extends Account {

    public SavingsAccount(String accountNumber,
                          Customer owner,
                          BigDecimal balance) {

        super(accountNumber, owner, balance);

        if (balance.compareTo(getMinimumBalance()) < 0) {
            throw new InvalidAmountException(
                "Savings account requires at least 100.00.");
        }
    }

    @Override
    protected BigDecimal getMonthlyInterestRate() {
        return new BigDecimal("0.02");
    }

    @Override
    protected BigDecimal getMinimumBalance() {
        return new BigDecimal("100.00");
    }
}