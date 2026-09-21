package io.payflux.payment.domain;

import java.time.Instant;
import java.util.Objects;

public class Payment {

    private final PaymentId id;
    private final String sourceAccountId;
    private final String destinationAccountId;
    private final Money money;
    private final String idempotencyKey;
    private final Instant createdAt;
    private final PaymentStatus status;

    public Payment(
            PaymentId id,
            String sourceAccountId,
            String destinationAccountId,
            Money money,
            String idempotencyKey,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id, "Payment id must not be null");
        this.sourceAccountId = Objects.requireNonNull(sourceAccountId, "Source account id must not be null");
        this.destinationAccountId = Objects.requireNonNull(destinationAccountId, "Destination account id must not be null");
        this.money = Objects.requireNonNull(money, "Money must not be null");
        this.idempotencyKey = Objects.requireNonNull(idempotencyKey, "Idempotency key must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created time must not be null");
        this.status = PaymentStatus.CREATED;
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

}