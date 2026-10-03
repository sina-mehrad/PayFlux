package io.payflux.payment.application.command;

import io.payflux.payment.domain.Currency;

import java.math.BigDecimal;
import java.util.Objects;

public record CreatePaymentCommand(
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        Currency currency,
        String idempotencyKey) {

    public CreatePaymentCommand {
        Objects.requireNonNull(sourceAccountId, "Source account id must not be null");
        Objects.requireNonNull(destinationAccountId, "Destination account id must not be null");
        Objects.requireNonNull(amount, "Amount must not be null");
        Objects.requireNonNull(currency, "Currency must not be null");
        Objects.requireNonNull(idempotencyKey, "Idempotency key must not be null");
    }

}