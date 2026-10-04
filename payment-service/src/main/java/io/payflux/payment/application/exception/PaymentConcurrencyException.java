package io.payflux.payment.application.exception;

import io.payflux.payment.domain.PaymentId;

public class PaymentConcurrencyException extends RuntimeException {

    public PaymentConcurrencyException(PaymentId paymentId) {
        super("Payment was modified concurrently: " + paymentId.value());
    }

}