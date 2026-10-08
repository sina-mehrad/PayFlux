package io.payflux.account.domain.reservation;

import io.payflux.account.domain.AccountId;
import io.payflux.account.domain.Currency;

import java.math.BigDecimal;
import java.util.Objects;

public class FundsReservation {

    private final FundsReservationId id;
    private final AccountId accountId;
    private final String paymentReference;
    private final Currency currency;
    private final BigDecimal amount;
    private FundsReservationStatus status;

    public FundsReservation(
            FundsReservationId id,
            AccountId accountId,
            String paymentReference,
            Currency currency,
            BigDecimal amount
    ) {
        this(
                id,
                accountId,
                paymentReference,
                currency,
                amount,
                FundsReservationStatus.RESERVED
        );
    }

    private FundsReservation(
            FundsReservationId id,
            AccountId accountId,
            String paymentReference,
            Currency currency,
            BigDecimal amount,
            FundsReservationStatus status
    ) {
        this.id = Objects.requireNonNull(id, "Funds reservation id must not be null");
        this.accountId = Objects.requireNonNull(accountId, "Account id must not be null");
        this.paymentReference = Objects.requireNonNull(paymentReference, "Payment reference must not be null");

        if (paymentReference.isBlank()) {
            throw new IllegalArgumentException("Payment reference must not be blank");
        }

        this.currency = Objects.requireNonNull(currency, "Currency must not be null");
        this.amount = Objects.requireNonNull(amount, "Reservation amount must not be null");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Reservation amount must be greater than zero"
            );
        }

        this.status = Objects.requireNonNull(status, "Funds reservation status must not be null");
    }

    public static FundsReservation rehydrate(
            FundsReservationId id,
            AccountId accountId,
            String paymentReference,
            Currency currency,
            BigDecimal amount,
            FundsReservationStatus status
    ) {
        return new FundsReservation(
                id,
                accountId,
                paymentReference,
                currency,
                amount,
                status
        );
    }

    public FundsReservationId id() {
        return id;
    }

    public AccountId accountId() {
        return accountId;
    }

    public String paymentReference() {
        return paymentReference;
    }

    public Currency currency() {
        return currency;
    }

    public BigDecimal amount() {
        return amount;
    }

    public FundsReservationStatus status() {
        return status;
    }

}