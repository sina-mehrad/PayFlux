package io.payflux.account.infrastructure.persistence.adapter;

import io.payflux.account.application.port.out.AccountRepository;
import io.payflux.account.domain.Account;
import io.payflux.account.domain.AccountId;
import io.payflux.account.infrastructure.persistence.entity.AccountEntity;
import io.payflux.account.infrastructure.persistence.mapper.AccountMapper;
import io.payflux.account.infrastructure.persistence.repository.JpaAccountRepository;
import org.springframework.stereotype.Repository;

import java.util.Objects;
import java.util.Optional;

@Repository
public class JpaAccountRepositoryAdapter implements AccountRepository {

    private final JpaAccountRepository jpaAccountRepository;
    private final AccountMapper accountMapper;

    public JpaAccountRepositoryAdapter(JpaAccountRepository jpaAccountRepository, AccountMapper accountMapper) {
        this.jpaAccountRepository = Objects
                .requireNonNull(jpaAccountRepository, "JPA account repository must not be null");
        this.accountMapper = Objects
                .requireNonNull(accountMapper, "Account mapper must not be null");
    }

    @Override
    public Optional<Account> findById(AccountId accountId) {
        Objects.requireNonNull(accountId, "Account id must not be null");

        return jpaAccountRepository
                .findById(accountId.value())
                .map(accountMapper::toDomain);
    }

    @Override
    public Account save(Account account) {
        Objects.requireNonNull(account, "Account must not be null");

        AccountEntity entity = accountMapper.toEntity(account);

        AccountEntity savedEntity = jpaAccountRepository.save(entity);

        return accountMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Account> findByIdForUpdate(AccountId accountId) {
        return jpaAccountRepository
                .findByIdForUpdate(accountId.value())
                .map(accountMapper::toDomain);
    }

}