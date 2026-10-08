package io.payflux.account.infrastructure.web.request;

import io.payflux.account.domain.Currency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ReserveFundsRequest(@NotBlank
                                  String paymentReference,

                                  @NotNull
                                  Currency currency,

                                  @NotNull
                                  @Positive
                                  BigDecimal amount) {
}