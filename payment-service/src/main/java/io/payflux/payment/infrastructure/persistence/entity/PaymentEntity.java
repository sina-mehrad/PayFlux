package io.payflux.payment.infrastructure.persistence.entity;

import io.payflux.payment.domain.Currency;
import io.payflux.payment.domain.PaymentFailureReason;
import io.payflux.payment.domain.PaymentStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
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
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private Currency currency;

    private String idempotencyKey;
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Column(name = "failure_reason")
    @Enumerated(EnumType.STRING)
    private PaymentFailureReason failureReason;

    @Column(name = "funds_reservation_reference")
    private String fundsReservationReference;

    @Version
    private Long version;

    public PaymentEntity(
            UUID id,
            String sourceAccountId,
            String destinationAccountId,
            BigDecimal amount,
            Currency currency,
            String idempotencyKey,
            Instant createdAt,
            PaymentStatus status,
            PaymentFailureReason failureReason,
            String fundsReservationReference,
            Long version) {
        this.id = id;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.amount = amount;
        this.currency = currency;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = createdAt;
        this.status = status;
        this.failureReason = failureReason;
        this.fundsReservationReference = fundsReservationReference;
        this.version = version;
    }

}