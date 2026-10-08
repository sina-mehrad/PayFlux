package io.payflux.account.infrastructure.persistence.entity;

import io.payflux.account.domain.Currency;
import io.payflux.account.domain.reservation.FundsReservationStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "funds_reservations")
public class FundsReservationEntity {

    @Id
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(name = "payment_reference", nullable = false, unique = true)
    private String paymentReference;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Currency currency;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private FundsReservationStatus status;

    protected FundsReservationEntity() {
    }

    public FundsReservationEntity(UUID id,
                                  String accountId,
                                  String paymentReference,
                                  Currency currency,
                                  BigDecimal amount,
                                  FundsReservationStatus status) {
        this.id = id;
        this.accountId = accountId;
        this.paymentReference = paymentReference;
        this.currency = currency;
        this.amount = amount;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public Currency getCurrency() {
        return currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public FundsReservationStatus getStatus() {
        return status;
    }

}