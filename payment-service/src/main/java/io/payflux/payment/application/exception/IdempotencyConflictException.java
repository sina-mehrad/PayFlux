package io.payflux.payment.application.exception;

public class IdempotencyConflictException extends RuntimeException {

    public IdempotencyConflictException(String idempotencyKey) {
        super("Idempotency key is already associated with a different payment: " + idempotencyKey);
    }

}