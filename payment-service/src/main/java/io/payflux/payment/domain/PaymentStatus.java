package io.payflux.payment.domain;

public enum PaymentStatus {
    CREATED,
    VALIDATING,
    FUNDS_RESERVED,
    PROCESSING,
    PROVIDER_PENDING,
    SUCCEEDED,
    FAILED,
    UNKNOWN,
    RECONCILIATION_REQUIRED
}