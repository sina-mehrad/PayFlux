package io.payflux.account.domain;

import io.payflux.account.domain.exception.InsufficientFundsException;

import java.math.BigDecimal;
import java.util.Objects;

public record AccountBalance(BigDecimal availableAmount,
                             BigDecimal reservedAmount) {

    public AccountBalance {
        Objects.requireNonNull(availableAmount, "Available amount must not be null");
        Objects.requireNonNull(reservedAmount, "Reserved amount must not be null");

        if (availableAmount.signum() < 0) {
            throw new IllegalArgumentException("Available amount must not be negative");
        }

        if (reservedAmount.signum() < 0) {
            throw new IllegalArgumentException("Reserved amount must not be negative");
        }

    }

    public AccountBalance reserve(BigDecimal amount) {
        Objects.requireNonNull(amount, "Reservation amount must not be null");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Reservation amount must be greater than zero");
        }

        if (availableAmount.compareTo(amount) < 0) {
            throw new InsufficientFundsException(availableAmount, amount);
        }

        return new AccountBalance(availableAmount.subtract(amount), reservedAmount.add(amount));
    }

}