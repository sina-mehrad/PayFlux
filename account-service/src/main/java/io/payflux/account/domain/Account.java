package io.payflux.account.domain;

import io.payflux.account.domain.exception.AccountInactiveException;
import io.payflux.account.domain.exception.UnsupportedAccountCurrencyException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Account {

    private final AccountId id;
    private final Map<Currency, AccountBalance> balances;
    private AccountStatus status;

    public Account(AccountId id, Map<Currency, AccountBalance> balances, AccountStatus status) {
        this.id = Objects.requireNonNull(id, "Account id must not be null");
        this.status = Objects.requireNonNull(status, "Account status must not be null");
        Objects.requireNonNull(balances, "Account balances must not be null");

        if (balances.isEmpty()) {
            throw new IllegalArgumentException("Account must have at least one balance");
        }

        balances.forEach((currency, balance) -> {
            Objects.requireNonNull(currency, "Balance currency must not be null");
            Objects.requireNonNull(balance, "Account balance must not be null");
        });

        this.balances = new HashMap<>(balances);
    }

    public void reserveFunds(Currency currency, BigDecimal amount) {
        Objects.requireNonNull(currency, "Currency must not be null");
        Objects.requireNonNull(amount, "Amount must not be null");

        if (status != AccountStatus.ACTIVE) {
            throw new AccountInactiveException(id, status);
        }

        AccountBalance currentBalance = balances.get(currency);

        if (currentBalance == null) {
            throw new UnsupportedAccountCurrencyException(id, currency);
        }

        AccountBalance updatedBalance = currentBalance.reserve(amount);

        balances.put(currency, updatedBalance);
    }

    public AccountId id() {
        return id;
    }

    public AccountStatus status() {
        return status;
    }

    public Map<Currency, AccountBalance> balances() {
        return Map.copyOf(balances);
    }

}