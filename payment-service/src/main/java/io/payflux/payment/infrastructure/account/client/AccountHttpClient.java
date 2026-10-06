package io.payflux.payment.infrastructure.account.client;

import io.payflux.payment.infrastructure.account.client.model.AccountHttpResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange("/api/accounts")
public interface AccountHttpClient {

    @GetExchange("/{id}")
    AccountHttpResponse getById(@PathVariable String id);

}