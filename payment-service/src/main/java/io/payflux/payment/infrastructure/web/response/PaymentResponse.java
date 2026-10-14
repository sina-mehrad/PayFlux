package io.payflux.payment.infrastructure.web.response;

import io.payflux.payment.domain.Currency;
import io.payflux.payment.domain.PaymentFailureReason;
import io.payflux.payment.domain.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        Currency currency,
        String idempotencyKey,
        PaymentStatus status,
        PaymentFailureReason failureReason,
        Instant createdAt,
        String fundsReservationReference) {
}