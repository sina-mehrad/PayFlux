package io.payflux.account.application.exception;

import io.payflux.account.domain.AccountId;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(AccountId accountId) {
        super("Account not found: " + accountId.value());
    }

}