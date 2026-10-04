package io.payflux.payment.application.exception;

import io.payflux.payment.domain.PaymentStatus;

public class InvalidPaymentStateTransitionException extends RuntimeException {

    public InvalidPaymentStateTransitionException(PaymentStatus currentStatus, PaymentStatus targetStatus) {
        super("Payment cannot transition from " + currentStatus + " to " + targetStatus);
    }

}