package io.payflux.payment.infrastructure.web.error;

import io.payflux.payment.application.exception.IdempotencyConflictException;
import io.payflux.payment.application.exception.PaymentConcurrencyException;
import io.payflux.payment.application.exception.PaymentNotFoundException;
import io.payflux.payment.domain.exception.InvalidPaymentStateTransitionException;
import io.payflux.payment.domain.exception.SameSourceAndDestinationAccountException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class PaymentExceptionHandler {

    @ExceptionHandler(IdempotencyConflictException.class)
    public ProblemDetail handleIdempotencyConflict(IdempotencyConflictException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        problemDetail.setTitle("Idempotency conflict");
        problemDetail.setDetail(exception.getMessage());

        return problemDetail;
    }

    @ExceptionHandler(PaymentConcurrencyException.class)
    public ProblemDetail handlePaymentConcurrency(PaymentConcurrencyException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        problemDetail.setTitle("Payment concurrency conflict");
        problemDetail.setDetail(exception.getMessage());

        return problemDetail;
    }

    @ExceptionHandler(PaymentNotFoundException.class)
    public ProblemDetail handlePaymentNotFound(PaymentNotFoundException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);

        problemDetail.setTitle("Payment not found");
        problemDetail.setDetail(exception.getMessage());

        return problemDetail;
    }

    @ExceptionHandler(InvalidPaymentStateTransitionException.class)
    public ProblemDetail handleInvalidPaymentStateTransition(InvalidPaymentStateTransitionException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        problemDetail.setTitle("Invalid payment state transition");
        problemDetail.setDetail(exception.getMessage());

        return problemDetail;
    }

    @ExceptionHandler(SameSourceAndDestinationAccountException.class)
    public ProblemDetail handleSameSourceAndDestinationAccount(SameSourceAndDestinationAccountException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        problemDetail.setTitle("Invalid payment accounts");
        problemDetail.setDetail(exception.getMessage());

        return problemDetail;
    }

}