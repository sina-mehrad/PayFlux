package io.payflux.account.infrastructure.persistence.entity;

import io.payflux.account.domain.AccountStatus;
import io.payflux.account.domain.Currency;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    private String id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    @Enumerated(EnumType.STRING)
    @ElementCollection(fetch = FetchType.EAGER)
    @Column(name = "currency", nullable = false)
    @CollectionTable(name = "account_supported_currencies", joinColumns = @JoinColumn(name = "account_id"))
    private Set<Currency> supportedCurrencies = new HashSet<>();

    protected AccountEntity() {
    }

    public AccountEntity(String id, AccountStatus status, Set<Currency> supportedCurrencies) {
        this.id = id;
        this.status = status;
        this.supportedCurrencies = new HashSet<>(supportedCurrencies);
    }

    public String getId() {
        return id;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Set<Currency> getSupportedCurrencies() {
        return Set.copyOf(supportedCurrencies);
    }

}