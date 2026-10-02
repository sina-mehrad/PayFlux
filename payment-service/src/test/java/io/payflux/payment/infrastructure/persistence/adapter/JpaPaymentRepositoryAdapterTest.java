package io.payflux.payment.infrastructure.persistence.adapter;

import io.payflux.payment.domain.Currency;
import io.payflux.payment.domain.Money;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;
import io.payflux.payment.infrastructure.persistence.entity.PaymentEntity;
import io.payflux.payment.infrastructure.persistence.mapper.PaymentMapper;
import io.payflux.payment.infrastructure.persistence.repository.JpaPaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaPaymentRepositoryAdapterTest {

    @Mock
    private JpaPaymentRepository jpaPaymentRepository;

    @Mock
    private PaymentMapper paymentMapper;

    @InjectMocks
    private JpaPaymentRepositoryAdapter adapter;

    @Test
    void shouldSavePayment() {
        Payment payment = new Payment(
                PaymentId.generate(),
                "source-account",
                "destination-account",
                new Money(new BigDecimal("100"), Currency.EUR),
                "idempotency-key-123",
                Instant.now()
        );

        PaymentEntity savedEntity = new PaymentEntity(
                payment.id().value(),
                payment.sourceAccountId(),
                payment.destinationAccountId(),
                payment.money().amount(),
                payment.money().currency(),
                payment.idempotencyKey(),
                payment.createdAt(),
                payment.status()
        );

        PaymentEntity entity = new PaymentEntity(
                payment.id().value(),
                payment.sourceAccountId(),
                payment.destinationAccountId(),
                payment.money().amount(),
                payment.money().currency(),
                payment.idempotencyKey(),
                payment.createdAt(),
                payment.status()
        );

        Payment rehydratedPayment = Payment.rehydrate(
                payment.id(),
                payment.sourceAccountId(),
                payment.destinationAccountId(),
                payment.money(),
                payment.idempotencyKey(),
                payment.createdAt(),
                payment.status()
        );

        when(paymentMapper.toEntity(payment)).thenReturn(entity);
        when(jpaPaymentRepository.save(entity)).thenReturn(savedEntity);
        when(paymentMapper.toDomain(savedEntity)).thenReturn(rehydratedPayment);

        Payment result = adapter.save(payment);

        verify(paymentMapper).toEntity(payment);
        verify(jpaPaymentRepository).save(entity);
        verify(paymentMapper).toDomain(savedEntity);

        assertSame(rehydratedPayment, result);

    }

    @Test
    void shouldRejectNullJpaPaymentRepository() {
        assertThrows(NullPointerException.class,
                () -> new JpaPaymentRepositoryAdapter(null, paymentMapper));
    }

    @Test
    void shouldRejectNullPaymentMapper() {
        assertThrows(NullPointerException.class,
                () -> new JpaPaymentRepositoryAdapter(jpaPaymentRepository, null));
    }

    @Test
    void shouldRejectNullPayment() {
        assertThrows(NullPointerException.class,
                () -> adapter.save(null)
        );
    }

}