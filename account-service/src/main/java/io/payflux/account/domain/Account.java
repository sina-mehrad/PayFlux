package io.payflux.account.domain;

import java.util.Objects;
import java.util.Set;

public class Account {

    private final AccountId id;
    private final Set<Currency> supportedCurrencies;
    private AccountStatus status;

    public Account(AccountId id, Set<Currency> supportedCurrencies, AccountStatus status) {
        this.id = Objects.requireNonNull(id, "Account id must not be null");
        this.status = Objects.requireNonNull(status, "Account status must not be null");
        Objects.requireNonNull(supportedCurrencies, "Supported currencies must not be null");

        if (supportedCurrencies.isEmpty()) {
            throw new IllegalArgumentException("Account must support at least one currency");
        }

        this.supportedCurrencies = Set.copyOf(supportedCurrencies);
    }

    public AccountId id() {
        return id;
    }

    public AccountStatus status() {
        return status;
    }

    public Set<Currency> supportedCurrencies() {
        return supportedCurrencies;
    }

}