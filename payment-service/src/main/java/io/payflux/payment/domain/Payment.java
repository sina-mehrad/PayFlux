package io.payflux.payment.domain;

import io.payflux.payment.domain.exception.InvalidPaymentStateTransitionException;
import io.payflux.payment.domain.exception.SameSourceAndDestinationAccountException;

import java.time.Instant;
import java.util.Objects;

public class Payment {

    private final PaymentId id;
    private final String sourceAccountId;
    private final String destinationAccountId;
    private final Money money;
    private final String idempotencyKey;
    private final Instant createdAt;
    private PaymentStatus status;
    private PaymentFailureReason failureReason;
    private String fundsReservationReference;

    public Payment(
            PaymentId id,
            String sourceAccountId,
            String destinationAccountId,
            Money money,
            String idempotencyKey,
            Instant createdAt
    ) {
        this(id,
                sourceAccountId,
                destinationAccountId,
                money,
                idempotencyKey,
                createdAt,
                PaymentStatus.CREATED,
                null,
                null);
    }

    private Payment(
            PaymentId id,
            String sourceAccountId,
            String destinationAccountId,
            Money money,
            String idempotencyKey,
            Instant createdAt,
            PaymentStatus status,
            PaymentFailureReason failureReason,
            String fundsReservationReference
    ) {
        this.id = Objects.requireNonNull(id, "Payment id must not be null");
        this.sourceAccountId = Objects.requireNonNull(sourceAccountId, "Source account id must not be null");
        this.destinationAccountId = Objects.requireNonNull(destinationAccountId, "Destination account id must not be null");

        if (sourceAccountId.equals(destinationAccountId)) {
            throw new SameSourceAndDestinationAccountException("Source and destination accounts must be different");
        }

        this.money = Objects.requireNonNull(money, "Money must not be null");
        this.idempotencyKey = Objects.requireNonNull(idempotencyKey, "Idempotency key must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created time must not be null");
        this.status = Objects.requireNonNull(status, "Payment status must not be null");
        this.failureReason = failureReason;
        this.fundsReservationReference = fundsReservationReference;
    }

    public static Payment rehydrate(
            PaymentId id,
            String sourceAccountId,
            String destinationAccountId,
            Money money,
            String idempotencyKey,
            Instant createdAt,
            PaymentStatus status,
            PaymentFailureReason failureReason,
            String fundsReservationReference
    ) {
        return new Payment(id,
                sourceAccountId,
                destinationAccountId,
                money,
                idempotencyKey,
                createdAt,
                status,
                failureReason,
                fundsReservationReference);
    }

    public PaymentId id() {
        return id;
    }

    public String sourceAccountId() {
        return sourceAccountId;
    }

    public String destinationAccountId() {
        return destinationAccountId;
    }

    public Money money() {
        return money;
    }

    public PaymentStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public String idempotencyKey() {
        return idempotencyKey;
    }

    public PaymentFailureReason failureReason() {
        return failureReason;
    }

    public String fundsReservationReference() {
        return fundsReservationReference;
    }

    public void startValidation() {
        if (status != PaymentStatus.CREATED) {
            throw new InvalidPaymentStateTransitionException(status, PaymentStatus.VALIDATING);
        }

        status = PaymentStatus.VALIDATING;
    }

    public void rejectValidation(PaymentFailureReason reason) {
        if (status != PaymentStatus.VALIDATING) {
            throw new InvalidPaymentStateTransitionException(status, PaymentStatus.FAILED);
        }

        this.failureReason = Objects.requireNonNull(reason, "Payment failure reason must not be null");

        status = PaymentStatus.FAILED;
    }

    public void markFundsReserved(String reservationReference) {
        if (status != PaymentStatus.VALIDATING) {
            throw new InvalidPaymentStateTransitionException(status, PaymentStatus.FUNDS_RESERVED);
        }

        Objects.requireNonNull(reservationReference, "Funds reservation reference must not be null");

        if (reservationReference.isBlank()) {
            throw new IllegalArgumentException("Funds reservation reference must not be blank");
        }

        this.fundsReservationReference = reservationReference;
        status = PaymentStatus.FUNDS_RESERVED;
    }

}