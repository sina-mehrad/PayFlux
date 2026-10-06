package io.payflux.account.infrastructure.persistence.mapper;

import io.payflux.account.domain.Account;
import io.payflux.account.domain.AccountId;
import io.payflux.account.infrastructure.persistence.entity.AccountEntity;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AccountMapper {

    public AccountEntity toEntity(Account account) {
        Objects.requireNonNull(account, "Account must not be null");

        return new AccountEntity(
                account.id().value(),
                account.status(),
                account.supportedCurrencies()
        );
    }

    public Account toDomain(AccountEntity entity) {
        Objects.requireNonNull(entity, "Account entity must not be null");

        return new Account(
                new AccountId(entity.getId()),
                entity.getSupportedCurrencies(),
                entity.getStatus()
        );
    }

}