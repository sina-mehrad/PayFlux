package io.payflux.account.infrastructure.persistence.entity;

import io.payflux.account.domain.AccountStatus;
import io.payflux.account.domain.Currency;
import jakarta.persistence.*;

import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    private String id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "account_supported_currencies",
            joinColumns = @JoinColumn(name = "account_id")
    )
    @MapKeyColumn(name = "currency")
    @MapKeyEnumerated(EnumType.STRING)
    private Map<Currency, AccountBalanceEmbeddable> balances = new HashMap<>();

    protected AccountEntity() {
    }

    public AccountEntity(String id, AccountStatus status, Map<Currency, AccountBalanceEmbeddable> balances) {
        this.id = id;
        this.status = status;
        this.balances = new HashMap<>(balances);
    }

    public String getId() {
        return id;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Map<Currency, AccountBalanceEmbeddable> getBalances() {
        return Map.copyOf(balances);
    }

}