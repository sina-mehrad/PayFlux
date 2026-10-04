package io.payflux.payment.domain;

import io.payflux.payment.application.exception.InvalidPaymentStateTransitionException;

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

    public Payment(
            PaymentId id,
            String sourceAccountId,
            String destinationAccountId,
            Money money,
            String idempotencyKey,
            Instant createdAt
    ) {
        this(id, sourceAccountId, destinationAccountId, money, idempotencyKey, createdAt, PaymentStatus.CREATED);
    }

    private Payment(
            PaymentId id,
            String sourceAccountId,
            String destinationAccountId,
            Money money,
            String idempotencyKey,
            Instant createdAt,
            PaymentStatus status
    ) {
        this.id = Objects.requireNonNull(id, "Payment id must not be null");
        this.sourceAccountId = Objects.requireNonNull(sourceAccountId, "Source account id must not be null");
        this.destinationAccountId = Objects.requireNonNull(destinationAccountId, "Destination account id must not be null");

        if (sourceAccountId.equalsIgnoreCase(destinationAccountId)) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }

        this.money = Objects.requireNonNull(money, "Money must not be null");
        this.idempotencyKey = Objects.requireNonNull(idempotencyKey, "Idempotency key must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created time must not be null");
        this.status = Objects.requireNonNull(status, "Payment status must not be null");
    }

    public static Payment rehydrate(
            PaymentId id,
            String sourceAccountId,
            String destinationAccountId,
            Money money,
            String idempotencyKey,
            Instant createdAt,
            PaymentStatus status
    ) {
        return new Payment(id, sourceAccountId, destinationAccountId, money, idempotencyKey, createdAt, status);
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

    public void startValidation() {
        if (status != PaymentStatus.CREATED) {
            throw new InvalidPaymentStateTransitionException(status, PaymentStatus.VALIDATING);
        }

        status = PaymentStatus.VALIDATING;
    }

}