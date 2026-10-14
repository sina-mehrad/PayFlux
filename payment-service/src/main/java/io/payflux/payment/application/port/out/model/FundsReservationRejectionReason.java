package io.payflux.payment.application.port.out.model;

public enum FundsReservationRejectionReason {
    INSUFFICIENT_FUNDS,
    SOURCE_ACCOUNT_NOT_FOUND,
    SOURCE_ACCOUNT_INACTIVE,
    CURRENCY_NOT_SUPPORTED
}