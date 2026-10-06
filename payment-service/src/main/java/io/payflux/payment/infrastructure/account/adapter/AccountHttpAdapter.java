package io.payflux.payment.infrastructure.account.adapter;

import io.payflux.payment.application.port.out.AccountQuery;
import io.payflux.payment.application.port.out.model.AccountDetails;
import io.payflux.payment.application.port.out.model.AccountStatus;
import io.payflux.payment.domain.Currency;
import io.payflux.payment.infrastructure.account.client.AccountHttpClient;
import io.payflux.payment.infrastructure.account.client.model.AccountHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class AccountHttpAdapter implements AccountQuery {

    private final AccountHttpClient accountHttpClient;

    public AccountHttpAdapter(AccountHttpClient accountHttpClient) {
        this.accountHttpClient = Objects.requireNonNull(accountHttpClient, "Account HTTP client must not be null");
    }

    @Override
    public Optional<AccountDetails> findById(String accountId) {
        Objects.requireNonNull(accountId, "Account id must not be null");

        try {
            AccountHttpResponse response = accountHttpClient.getById(accountId);

            return Optional.of(this.toAccountDetails(response));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    private AccountDetails toAccountDetails(AccountHttpResponse response) {
        return new AccountDetails(
                response.id(),
                AccountStatus.valueOf(response.status()),
                response.supportedCurrencies()
                        .stream()
                        .map(Currency::valueOf)
                        .collect(Collectors.toUnmodifiableSet())
        );
    }

}