package io.payflux.payment.infrastructure.persistence.adapter;

import io.payflux.payment.domain.Currency;
import io.payflux.payment.domain.Money;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;
import io.payflux.payment.infrastructure.persistence.entity.PaymentEntity;
import io.payflux.payment.infrastructure.persistence.repository.JpaPaymentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Testcontainers
class JpaPaymentRepositoryAdapterIT {

    @Container
    @ServiceConnection
    private static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18");

    @Autowired
    private JpaPaymentRepositoryAdapter adapter;

    @Autowired
    private JpaPaymentRepository jpaPaymentRepository;

    @Test
    void shouldPersistPayment() {
        Payment payment = new Payment(
                PaymentId.generate(),
                "source-account",
                "destination-account",
                new Money(new BigDecimal("100"), Currency.EUR),
                "idempotency-key-123",
                Instant.now().truncatedTo(ChronoUnit.MICROS)
        );

        Payment savedPayment = adapter.save(payment);

        PaymentEntity entity = jpaPaymentRepository
                .findById(payment.id().value())
                .orElseThrow();

        assertEquals(payment.id(), savedPayment.id());
        assertEquals(payment.sourceAccountId(), savedPayment.sourceAccountId());
        assertEquals(payment.destinationAccountId(), savedPayment.destinationAccountId());
        assertEquals(payment.money(), savedPayment.money());
        assertEquals(payment.idempotencyKey(), savedPayment.idempotencyKey());
        assertEquals(payment.createdAt(), savedPayment.createdAt());
        assertEquals(payment.status(), savedPayment.status());

        assertEquals(payment.id().value(), entity.getId());
        assertEquals(payment.sourceAccountId(), entity.getSourceAccountId());
        assertEquals(payment.destinationAccountId(), entity.getDestinationAccountId());
        assertEquals(payment.money().amount(), entity.getAmount());
        assertEquals(payment.money().currency(), entity.getCurrency());
        assertEquals(payment.idempotencyKey(), entity.getIdempotencyKey());
        assertEquals(payment.createdAt(), entity.getCreatedAt());
        assertEquals(payment.status(), entity.getStatus());
    }

}