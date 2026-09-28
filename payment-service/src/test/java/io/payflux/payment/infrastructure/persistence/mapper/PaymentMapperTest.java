package io.payflux.payment.infrastructure.persistence.mapper;

import io.payflux.payment.domain.Currency;
import io.payflux.payment.domain.Money;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;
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

}