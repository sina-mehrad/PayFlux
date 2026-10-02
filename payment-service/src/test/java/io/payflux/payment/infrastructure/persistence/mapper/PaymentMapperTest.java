package io.payflux.payment.infrastructure.persistence.mapper;

import io.payflux.payment.domain.*;
import io.payflux.payment.infrastructure.persistence.entity.PaymentEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PaymentMapperTest {

    private final PaymentMapper mapper = Mappers.getMapper(PaymentMapper.class);

    @Test
    void shouldMapPaymentToEntity() {
        Instant createdAt = Instant.now();

        Payment payment = new Payment(
                new PaymentId(UUID.randomUUID()),
                "source-account",
                "destination-account",
                new Money(new BigDecimal("100"), Currency.EUR),
                "idempotency-key-123",
                createdAt
        );

        PaymentEntity entity = mapper.toEntity(payment);

        assertNotNull(entity);

        assertEquals(payment.id().value(), entity.getId());

        assertEquals(payment.sourceAccountId(), entity.getSourceAccountId());

        assertEquals(payment.destinationAccountId(), entity.getDestinationAccountId());

        assertEquals(payment.money().amount(), entity.getAmount());

        assertEquals(payment.money().currency().name(), entity.getCurrency().name());

        assertEquals(payment.idempotencyKey(), entity.getIdempotencyKey());

        assertEquals(payment.createdAt(), entity.getCreatedAt());

        assertEquals(payment.status().name(), entity.getStatus().name());
    }

    @Test
    void shouldMapEntityToPayment() {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.now();

        PaymentEntity entity = new PaymentEntity(
                id,
                "source-account",
                "destination-account",
                new BigDecimal("100"),
                Currency.EUR,
                "idempotency-key-123",
                createdAt,
                PaymentStatus.SUCCEEDED
        );

        Payment payment = mapper.toDomain(entity);

        assertNotNull(payment);
        assertEquals(id, payment.id().value());
        assertEquals(entity.getSourceAccountId(), payment.sourceAccountId());
        assertEquals(entity.getDestinationAccountId(), payment.destinationAccountId());
        assertEquals(entity.getAmount(), payment.money().amount());
        assertEquals(entity.getCurrency(), payment.money().currency());
        assertEquals(entity.getIdempotencyKey(), payment.idempotencyKey());
        assertEquals(entity.getCreatedAt(), payment.createdAt());
        assertEquals(PaymentStatus.SUCCEEDED, payment.status());
    }

}