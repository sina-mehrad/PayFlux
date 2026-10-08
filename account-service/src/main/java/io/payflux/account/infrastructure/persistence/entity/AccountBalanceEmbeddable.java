package io.payflux.account.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class AccountBalanceEmbeddable {

    @Column(name = "available_amount", nullable = false)
    private BigDecimal availableAmount;

    @Column(name = "reserved_amount", nullable = false)
    private BigDecimal reservedAmount;

    protected AccountBalanceEmbeddable() {
    }

    public AccountBalanceEmbeddable(BigDecimal availableAmount, BigDecimal reservedAmount) {
        this.availableAmount = availableAmount;
        this.reservedAmount = reservedAmount;
    }

    public BigDecimal getAvailableAmount() {
        return availableAmount;
    }

    public BigDecimal getReservedAmount() {
        return reservedAmount;
    }

}