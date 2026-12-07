package com.bank.factory;

import java.math.BigDecimal;

import com.bank.model.Account;
import com.bank.model.Customer;

public interface AccountFactory {

    Account createAccount(String accountNumber,
                          Customer owner,
                          BigDecimal initialBalance);
}