package io.payflux.account.application.exception;

public class FundsReservationConflictException extends RuntimeException {

    public FundsReservationConflictException(String paymentReference) {
        super("Payment reference is already associated with a different funds reservation: " + paymentReference);
    }

}