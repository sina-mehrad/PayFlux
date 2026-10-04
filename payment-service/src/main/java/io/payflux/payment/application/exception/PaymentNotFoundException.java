package io.payflux.payment.application.exception;

import io.payflux.payment.domain.PaymentId;

public class PaymentNotFoundException extends RuntimeException {

    public PaymentNotFoundException(PaymentId paymentId) {
        super("Payment not found: " + paymentId.value());
    }

}