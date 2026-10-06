package io.payflux.account.infrastructure.web.response;

import io.payflux.account.domain.AccountStatus;
import io.payflux.account.domain.Currency;

import java.util.Set;

public record AccountResponse(String id,
                              AccountStatus status,
                              Set<Currency> supportedCurrencies) {
}