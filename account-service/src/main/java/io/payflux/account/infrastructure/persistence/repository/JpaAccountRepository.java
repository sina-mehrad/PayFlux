package io.payflux.account.infrastructure.persistence.repository;

import io.payflux.account.infrastructure.persistence.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaAccountRepository extends JpaRepository<AccountEntity, String> {
}