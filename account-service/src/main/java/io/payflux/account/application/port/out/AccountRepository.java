package io.payflux.account.application.port.out;

import io.payflux.account.domain.Account;
import io.payflux.account.domain.AccountId;

import java.util.Optional;

public interface AccountRepository {

    Optional<Account> findById(AccountId accountId);

    Account save(Account account);

    Optional<Account> findByIdForUpdate(AccountId accountId);

}