package io.payflux.account.application.command;

import io.payflux.account.domain.AccountId;
import io.payflux.account.domain.Currency;

import java.math.BigDecimal;
import java.util.Objects;

public record ReserveFundsCommand(
        AccountId accountId,
        String paymentReference,
        Currency currency,
        BigDecimal amount) {

    public ReserveFundsCommand {
        Objects.requireNonNull(accountId, "Account id must not be null");
        Objects.requireNonNull(paymentReference, "Payment reference must not be null");
        Objects.requireNonNull(currency, "Currency must not be null");
        Objects.requireNonNull(amount, "Amount must not be null");

        if (paymentReference.isBlank()) {
            throw new IllegalArgumentException("Payment reference must not be blank");
        }

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

}