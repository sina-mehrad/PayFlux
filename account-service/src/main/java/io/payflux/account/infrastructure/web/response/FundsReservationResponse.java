package io.payflux.account.infrastructure.web.response;

import io.payflux.account.domain.Currency;
import io.payflux.account.domain.reservation.FundsReservationStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record FundsReservationResponse(UUID reservationId,
                                       String accountId,
                                       String paymentReference,
                                       Currency currency,
                                       BigDecimal amount,
                                       FundsReservationStatus status) {
}