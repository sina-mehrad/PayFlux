package io.payflux.payment.infrastructure.web.request;

import io.payflux.payment.domain.Currency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreatePaymentRequest(
        @NotBlank
        String sourceAccountId,

        @NotBlank
        String destinationAccountId,

        @NotNull
        @Positive
        BigDecimal amount,

        @NotNull
        Currency currency,

        @NotBlank
        String idempotencyKey) {
}