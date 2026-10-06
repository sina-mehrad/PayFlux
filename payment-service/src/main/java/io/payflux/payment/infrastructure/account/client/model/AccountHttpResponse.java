package io.payflux.payment.infrastructure.account.client.model;

import java.util.Set;

public record AccountHttpResponse(String id,
                                  String status,
                                  Set<String> supportedCurrencies) {
}