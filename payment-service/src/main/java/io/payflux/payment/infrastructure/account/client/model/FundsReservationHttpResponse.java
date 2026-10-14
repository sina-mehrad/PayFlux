package io.payflux.payment.infrastructure.account.client.model;

import java.math.BigDecimal;
import java.util.UUID;

public record FundsReservationHttpResponse(UUID reservationId,
                                           String accountId,
                                           String paymentReference,
                                           String currency,
                                           BigDecimal amount,
                                           String status) {
}