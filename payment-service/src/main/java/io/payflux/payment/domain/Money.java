package io.payflux.payment.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(BigDecimal amount,
                    Currency currency) {

    public Money {
        Objects.requireNonNull(amount, "Amount must not be null");

        Objects.requireNonNull(currency, "Currency must not be null");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

}