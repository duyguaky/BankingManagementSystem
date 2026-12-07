package com.bank.factory;

import java.math.BigDecimal;

import com.bank.model.Account;
import com.bank.model.SavingsAccount;
import com.bank.model.Customer;

public class SavingsAccountFactory implements AccountFactory {

    @Override
    public Account createAccount(String accountNumber,
                                 Customer owner,
                                 BigDecimal initialBalance) {

        return new SavingsAccount(
            accountNumber, owner, initialBalance
        );
    }
}