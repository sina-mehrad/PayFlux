package io.payflux.account.domain.exception;

import io.payflux.account.domain.AccountId;
import io.payflux.account.domain.AccountStatus;

public class AccountInactiveException extends RuntimeException {

    public AccountInactiveException(AccountId accountId, AccountStatus status) {
        super("Account " + accountId.value() + " is not active: " + status);
    }

}