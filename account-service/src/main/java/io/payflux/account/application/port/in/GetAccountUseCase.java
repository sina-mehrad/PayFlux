package io.payflux.account.application.port.in;

import io.payflux.account.domain.Account;
import io.payflux.account.domain.AccountId;

import java.util.Optional;

public interface GetAccountUseCase {

    Optional<Account> findById(AccountId accountId);

}