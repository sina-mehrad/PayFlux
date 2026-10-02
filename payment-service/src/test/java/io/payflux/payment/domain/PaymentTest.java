package io.payflux.payment.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentTest {

    @Test
    void shouldCreatePaymentWithCreatedStatus() {
        Payment payment = new Payment(
                PaymentId.generate(),
                "source-account",
                "destination-account",
                new Money(new BigDecimal("100"), Currency.EUR),
                "idempotency-key-123",
                Instant.now());

        assertEquals(PaymentStatus.CREATED, payment.status());
    }

    @Test
    void shouldRejectNullPaymentId() {
        assertThrows(NullPointerException.class,
                () -> new Payment(
                        null,
                        "source-account",
                        "destination-account",
                        new Money(new BigDecimal("100"), Currency.EUR),
                        "idempotency-key-123",
                        Instant.now()));
    }

    @Test
    void shouldRejectNullSourceAccountId() {
        assertThrows(NullPointerException.class,
                () -> new Payment(
                        PaymentId.generate(),
                        null,
                        "destination-account",
                        new Money(new BigDecimal("100"), Currency.EUR),
                        "idempotency-key-123",
                        Instant.now()
                )
        );
    }

    @Test
    void shouldRejectNullDestinationAccountId() {
        assertThrows(NullPointerException.class,
                () -> new Payment(
                        PaymentId.generate(),
                        "source-account",
                        null,
                        new Money(new BigDecimal("100"), Currency.EUR),
                        "idempotency-key-123",
                        Instant.now()
                )
        );
    }

    @Test
    void shouldRejectNullMoney() {
        assertThrows(NullPointerException.class,
                () -> new Payment(
                        PaymentId.generate(),
                        "source-account",
                        "destination-account",
                        null,
                        "idempotency-key-123",
                        Instant.now()
                )
        );
    }

    @Test
    void shouldRejectNullIdempotencyKey() {
        assertThrows(
                NullPointerException.class,
                () -> new Payment(
                        PaymentId.generate(),
                        "source-account",
                        "destination-account",
                        new Money(new BigDecimal("100"), Currency.EUR),
                        null,
                        Instant.now()
                )
        );
    }

    @Test
    void shouldRejectNullCreatedAt() {
        assertThrows(NullPointerException.class,
                () -> new Payment(
                        PaymentId.generate(),
                        "source-account",
                        "destination-account",
                        new Money(new BigDecimal("100"), Currency.EUR),
                        "idempotency-key-123",
                        null
                )
        );
    }

    @Test
    void shouldRehydratePaymentWithExistingStatus() {
        PaymentId paymentId = PaymentId.generate();
        Money money = new Money(new BigDecimal("100"), Currency.EUR);
        Instant createdAt = Instant.now();

        Payment payment = Payment.rehydrate(
                paymentId,
                "source-account",
                "destination-account",
                money,
                "idempotency-key-123",
                createdAt,
                PaymentStatus.SUCCEEDED
        );

        assertEquals(paymentId, payment.id());
        assertEquals("source-account", payment.sourceAccountId());
        assertEquals("destination-account", payment.destinationAccountId());
        assertEquals(money, payment.money());
        assertEquals("idempotency-key-123", payment.idempotencyKey());
        assertEquals(createdAt, payment.createdAt());
        assertEquals(PaymentStatus.SUCCEEDED, payment.status());
    }

    @Test
    void shouldRejectNullStatusWhenRehydrating() {
        assertThrows(
                NullPointerException.class,
                () -> Payment.rehydrate(
                        PaymentId.generate(),
                        "source-account",
                        "destination-account",
                        new Money(new BigDecimal("100"), Currency.EUR),
                        "idempotency-key-123",
                        Instant.now(),
                        null
                )
        );
    }

}