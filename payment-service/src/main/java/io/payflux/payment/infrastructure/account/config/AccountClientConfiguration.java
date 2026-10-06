package io.payflux.payment.infrastructure.account.config;

import io.payflux.payment.infrastructure.account.client.AccountHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class AccountClientConfiguration {

    @Bean
    AccountHttpClient accountHttpClient(RestClient.Builder restClientBuilder,
                                        @Value("${clients.account-service.base-url}")
                                        String baseUrl) {
        RestClient restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);

        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();

        return factory.createClient(AccountHttpClient.class);
    }

}