package io.payflux.payment.infrastructure.account.adapter;

import io.payflux.payment.application.port.out.FundsReservation;
import io.payflux.payment.application.port.out.model.FundsReservationRejectionReason;
import io.payflux.payment.application.port.out.model.FundsReservationResult;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.infrastructure.account.client.AccountHttpClient;
import io.payflux.payment.infrastructure.account.client.model.FundsReservationHttpResponse;
import io.payflux.payment.infrastructure.account.client.model.ReserveFundsHttpRequest;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;

import java.util.Objects;

@Component
public class AccountFundsReservationAdapter implements FundsReservation {

    private final AccountHttpClient accountHttpClient;

    public AccountFundsReservationAdapter(AccountHttpClient accountHttpClient) {
        this.accountHttpClient = Objects
                .requireNonNull(accountHttpClient, "Account HTTP client must not be null");
    }

    @Override
    public FundsReservationResult reserve(Payment payment) {
        Objects.requireNonNull(payment, "Payment must not be null");

        try {
            FundsReservationHttpResponse response = accountHttpClient.reserveFunds(
                    payment.sourceAccountId(),
                    new ReserveFundsHttpRequest(
                            payment.id().value().toString(),
                            payment.money().currency().name(),
                            payment.money().amount()));

            return FundsReservationResult.success(response.reservationId().toString());
        } catch (RestClientResponseException e) {
            return handleBusinessRejection(e);
        }
    }

    private FundsReservationResult handleBusinessRejection(RestClientResponseException exception) {
        ProblemDetail problem = exception.getResponseBodyAs(ProblemDetail.class);

        if (problem == null || problem.getProperties() == null) {
            throw exception;
        }

        Object code = problem.getProperties().get("code");

        if (!(code instanceof String errorCode)) {
            throw exception;
        }

        return switch (errorCode) {
            case "ACCOUNT_NOT_FOUND" ->
                    FundsReservationResult.rejected(FundsReservationRejectionReason.SOURCE_ACCOUNT_NOT_FOUND);

            case "ACCOUNT_INACTIVE" ->
                    FundsReservationResult.rejected(FundsReservationRejectionReason.SOURCE_ACCOUNT_INACTIVE);

            case "UNSUPPORTED_CURRENCY" ->
                    FundsReservationResult.rejected(FundsReservationRejectionReason.CURRENCY_NOT_SUPPORTED);

            case "INSUFFICIENT_FUNDS" ->
                    FundsReservationResult.rejected(FundsReservationRejectionReason.INSUFFICIENT_FUNDS);

            default -> throw exception;
        };
    }

}