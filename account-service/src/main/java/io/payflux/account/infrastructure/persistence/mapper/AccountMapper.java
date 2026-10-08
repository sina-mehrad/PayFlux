package io.payflux.account.infrastructure.persistence.mapper;

import io.payflux.account.domain.Account;
import io.payflux.account.domain.AccountBalance;
import io.payflux.account.domain.AccountId;
import io.payflux.account.domain.Currency;
import io.payflux.account.infrastructure.persistence.entity.AccountBalanceEmbeddable;
import io.payflux.account.infrastructure.persistence.entity.AccountEntity;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

import static java.util.stream.Collectors.toMap;

@Component
public class AccountMapper {

    public AccountEntity toEntity(Account account) {
        Objects.requireNonNull(account, "Account must not be null");

        Map<Currency, AccountBalanceEmbeddable> balances = account.balances()
                .entrySet()
                .stream()
                .collect(toMap(
                        Map.Entry::getKey,
                        entry -> new AccountBalanceEmbeddable(
                                entry.getValue().availableAmount(),
                                entry.getValue().reservedAmount())));

        return new AccountEntity(
                account.id().value(),
                account.status(),
                balances);
    }

    public Account toDomain(AccountEntity entity) {
        Objects.requireNonNull(entity, "Account entity must not be null");

        Map<Currency, AccountBalance> balances = entity.getBalances().entrySet().stream()
                .collect(toMap(
                        Map.Entry::getKey,
                        entry -> new AccountBalance(
                                entry.getValue().getAvailableAmount(),
                                entry.getValue().getReservedAmount()
                        )
                ));

        return new Account(
                new AccountId(entity.getId()),
                balances,
                entity.getStatus()
        );
    }

}