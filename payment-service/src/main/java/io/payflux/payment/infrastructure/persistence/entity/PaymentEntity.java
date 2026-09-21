package io.payflux.payment.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentEntity {

    @Id
    private UUID id;

    private String sourceAccountId;
    private String destinationAccountId;
    private String amount;
    private String currency;
    private String idempotencyKey;
    private Instant createdAt;
    private String status;

    public PaymentEntity(
            UUID id,
            String sourceAccountId,
            String destinationAccountId,
            String amount,
            String currency,
            String idempotencyKey,
            Instant createdAt,
            String status) {
        this.id = id;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.amount = amount;
        this.currency = currency;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = createdAt;
        this.status = status;
    }

}