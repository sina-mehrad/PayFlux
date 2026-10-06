package io.payflux.account.infrastructure.config;

import io.payflux.account.application.AccountService;
import io.payflux.account.application.port.out.AccountRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AccountConfiguration {

    @Bean
    AccountService accountService(AccountRepository accountRepository) {
        return new AccountService(accountRepository);
    }

}