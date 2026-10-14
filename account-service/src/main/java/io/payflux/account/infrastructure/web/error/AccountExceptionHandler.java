package io.payflux.account.infrastructure.web.error;

import io.payflux.account.application.exception.AccountNotFoundException;
import io.payflux.account.application.exception.FundsReservationConflictException;
import io.payflux.account.domain.exception.AccountInactiveException;
import io.payflux.account.domain.exception.InsufficientFundsException;
import io.payflux.account.domain.exception.UnsupportedAccountCurrencyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AccountExceptionHandler {

    @ExceptionHandler(AccountNotFoundException.class)
    public ProblemDetail handleAccountNotFound(AccountNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);

        problem.setTitle("Account not found");
        problem.setDetail(exception.getMessage());
        problem.setProperty("code", "ACCOUNT_NOT_FOUND");

        return problem;
    }

    @ExceptionHandler(AccountInactiveException.class)
    public ProblemDetail handleAccountInactive(AccountInactiveException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        problem.setTitle("Account inactive");
        problem.setDetail(exception.getMessage());
        problem.setProperty("code", "ACCOUNT_INACTIVE");

        return problem;
    }

    @ExceptionHandler(UnsupportedAccountCurrencyException.class)
    public ProblemDetail handleUnsupportedCurrency(UnsupportedAccountCurrencyException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        problem.setTitle("Unsupported account currency");
        problem.setDetail(exception.getMessage());
        problem.setProperty("code", "UNSUPPORTED_CURRENCY");

        return problem;
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ProblemDetail handleInsufficientFunds(InsufficientFundsException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        problem.setTitle("Insufficient funds");
        problem.setDetail(exception.getMessage());
        problem.setProperty("code", "INSUFFICIENT_FUNDS");

        return problem;
    }

    @ExceptionHandler(FundsReservationConflictException.class)
    public ProblemDetail handleReservationConflict(FundsReservationConflictException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        problem.setTitle("Funds reservation conflict");
        problem.setDetail(exception.getMessage());
        problem.setProperty("code", "FUNDS_RESERVATION_CONFLICT");

        return problem;
    }

}