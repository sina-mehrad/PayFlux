package io.payflux.payment.infrastructure.account.client.model;

import java.math.BigDecimal;

public record ReserveFundsHttpRequest(String paymentReference,
                                      String currency,
                                      BigDecimal amount) {
}