package io.payflux.account.domain.exception;

import io.payflux.account.domain.AccountId;
import io.payflux.account.domain.Currency;

public class UnsupportedAccountCurrencyException extends RuntimeException {

    public UnsupportedAccountCurrencyException(AccountId accountId, Currency currency) {
        super("Account " + accountId.value() + " does not support currency: " + currency);
    }

}