package io.payflux.payment.application.port.out.model;

import io.payflux.payment.domain.Currency;

import java.util.Set;

public record AccountDetails(String accountId,
                             AccountStatus status,
                             Set<Currency> supportedCurrencies) {
}