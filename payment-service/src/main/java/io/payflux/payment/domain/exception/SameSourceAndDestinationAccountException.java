package io.payflux.payment.domain.exception;

public class SameSourceAndDestinationAccountException extends RuntimeException {

    public SameSourceAndDestinationAccountException(String message) {
        super(message);
    }

}