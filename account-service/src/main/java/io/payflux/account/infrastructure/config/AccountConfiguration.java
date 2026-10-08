package io.payflux.account.infrastructure.config;

import io.payflux.account.application.AccountService;
import io.payflux.account.application.FundsReservationService;
import io.payflux.account.application.port.in.ReserveFundsUseCase;
import io.payflux.account.application.port.out.AccountRepository;
import io.payflux.account.application.port.out.FundsReservationRepository;
import io.payflux.account.infrastructure.transaction.TransactionalReserveFundsUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AccountConfiguration {

    @Bean
    AccountService accountService(AccountRepository accountRepository) {
        return new AccountService(accountRepository);
    }

    @Bean
    ReserveFundsUseCase reserveFundsUseCase(AccountRepository accountRepository,
                                            FundsReservationRepository fundsReservationRepository) {
        FundsReservationService service = new FundsReservationService(accountRepository, fundsReservationRepository);

        return new TransactionalReserveFundsUseCase(service);
    }

}