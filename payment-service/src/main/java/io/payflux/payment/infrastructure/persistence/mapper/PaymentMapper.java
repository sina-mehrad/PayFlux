package io.payflux.payment.infrastructure.persistence.mapper;

import io.payflux.payment.domain.Payment;
import io.payflux.payment.infrastructure.persistence.entity.PaymentEntity;

import java.util.Objects;

public class PaymentMapper {

    public PaymentEntity toEntity(Payment payment) {
        Objects.requireNonNull(payment, "Payment must not be null");

        return new PaymentEntity(
                payment.id().value(),
                payment.sourceAccountId(),
                payment.destinationAccountId(),
                payment.money().amount().toString(),
                payment.money().currency().name(),
                payment.idempotencyKey(),
                payment.createdAt(),
                payment.status().name());
    }

}