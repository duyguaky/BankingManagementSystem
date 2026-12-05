package com.bank.model;

import java.math.BigDecimal;

public class CheckingAccount extends Account {

    public CheckingAccount(String accountNumber,
                           Customer owner,
                           BigDecimal balance) {

        super(accountNumber, owner, balance);
    }

    @Override
    protected BigDecimal getMonthlyInterestRate() {
        return new BigDecimal("0.005");
    }

    @Override
    protected BigDecimal getMinimumBalance() {
        return BigDecimal.ZERO;
    }
}