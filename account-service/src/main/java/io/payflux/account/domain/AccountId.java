package io.payflux.account.domain;

import java.util.Objects;

public record AccountId(String value) {

    public AccountId {
        Objects.requireNonNull(value, "Account id must not be null");

        if (value.isBlank()) {
            throw new IllegalArgumentException("Account id must not be blank");
        }
    }

}