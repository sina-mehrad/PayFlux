package io.payflux.payment.application.port.out.model;

public enum PaymentIneligibilityReason {
    SOURCE_ACCOUNT_NOT_FOUND,
    SOURCE_ACCOUNT_INACTIVE,
    DESTINATION_ACCOUNT_NOT_FOUND,
    DESTINATION_ACCOUNT_INACTIVE,
    CURRENCY_NOT_SUPPORTED
}