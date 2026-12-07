package com.bank.factory;

import java.math.BigDecimal;

import com.bank.model.Account;
import com.bank.model.CheckingAccount;
import com.bank.model.Customer;

public class CheckingAccountFactory implements AccountFactory {

    @Override
    public Account createAccount(String accountNumber,
                                 Customer owner,
                                 BigDecimal initialBalance) {

        return new CheckingAccount(
            accountNumber, owner, initialBalance
        );
    }
}