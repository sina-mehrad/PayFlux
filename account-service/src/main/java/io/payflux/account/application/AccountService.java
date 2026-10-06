package io.payflux.account.application;

import io.payflux.account.application.port.in.GetAccountUseCase;
import io.payflux.account.application.port.out.AccountRepository;
import io.payflux.account.domain.Account;
import io.payflux.account.domain.AccountId;

import java.util.Objects;
import java.util.Optional;

public class AccountService implements GetAccountUseCase {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = Objects.requireNonNull(accountRepository, "Account repository must not be null");
    }

    @Override
    public Optional<Account> findById(AccountId accountId) {
        Objects.requireNonNull(accountId, "Account id must not be null");

        return accountRepository.findById(accountId);
    }

}