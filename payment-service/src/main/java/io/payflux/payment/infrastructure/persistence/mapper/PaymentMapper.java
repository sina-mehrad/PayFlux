package io.payflux.payment.infrastructure.persistence.mapper;

import io.payflux.payment.application.port.out.model.VersionedPayment;
import io.payflux.payment.domain.Money;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;
import io.payflux.payment.infrastructure.persistence.entity.PaymentEntity;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class PaymentMapper {

    public PaymentEntity toEntity(Payment payment) {
        Objects.requireNonNull(payment, "Payment must not be null");

        return new PaymentEntity(
                payment.id().value(),
                payment.sourceAccountId(),
                payment.destinationAccountId(),
                payment.money().amount(),
                payment.money().currency(),
                payment.idempotencyKey(),
                payment.createdAt(),
                payment.status(),
                payment.failureReason(),
                payment.fundsReservationReference(),
                null
        );
    }

    public PaymentEntity toEntity(VersionedPayment versionedPayment) {
        Objects.requireNonNull(versionedPayment, "Versioned payment must not be null");

        Payment payment = versionedPayment.payment();

        return new PaymentEntity(
                payment.id().value(),
                payment.sourceAccountId(),
                payment.destinationAccountId(),
                payment.money().amount(),
                payment.money().currency(),
                payment.idempotencyKey(),
                payment.createdAt(),
                payment.status(),
                payment.failureReason(),
                payment.fundsReservationReference(),
                versionedPayment.version()
        );
    }

    public Payment toDomain(PaymentEntity entity) {
        Objects.requireNonNull(entity, "Payment entity must not be null");

        return Payment.rehydrate(
                new PaymentId(entity.getId()),
                entity.getSourceAccountId(),
                entity.getDestinationAccountId(),
                new Money(entity.getAmount(), entity.getCurrency()),
                entity.getIdempotencyKey(),
                entity.getCreatedAt(),
                entity.getStatus(),
                entity.getFailureReason(),
                entity.getFundsReservationReference()
        );
    }

}