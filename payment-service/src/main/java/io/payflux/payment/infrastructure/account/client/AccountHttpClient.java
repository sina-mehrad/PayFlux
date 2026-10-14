package io.payflux.payment.infrastructure.account.client;

import io.payflux.payment.infrastructure.account.client.model.AccountHttpResponse;
import io.payflux.payment.infrastructure.account.client.model.FundsReservationHttpResponse;
import io.payflux.payment.infrastructure.account.client.model.ReserveFundsHttpRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange("/api/accounts")
public interface AccountHttpClient {

    @GetExchange("/{id}")
    AccountHttpResponse getById(@PathVariable String id);

    @PostExchange("/{accountId}/reservations")
    FundsReservationHttpResponse reserveFunds(@PathVariable String accountId,
                                              @RequestBody ReserveFundsHttpRequest request);

}