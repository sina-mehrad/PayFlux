package io.payflux.payment.application;

import io.payflux.payment.application.port.out.PaymentRepository;
import io.payflux.payment.domain.Currency;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {

    @Test
    void shouldCreatePaymentFromCommand() {
        PaymentRepository repository = payment -> payment;

        PaymentService service = new PaymentService(repository);

        CreatePaymentCommand command = new CreatePaymentCommand(
                "source-account",
                "destination-account",
                new BigDecimal("100"),
                Currency.EUR,
                "idempotency-key-123"
        );

        Payment payment = service.createPayment(command);

        assertNotNull(payment.id());

        assertEquals("source-account", payment.sourceAccountId());

        assertEquals("destination-account", payment.destinationAccountId());

        assertEquals(PaymentStatus.CREATED, payment.status());

    }

    @Test
    void shouldSavePaymentWhenCreatingPayment() {
        class InMemoryPaymentRepository implements PaymentRepository {
            private Payment savedPayment;

            @Override
            public Payment save(Payment payment) {
                this.savedPayment = payment;
                return payment;
            }

            public Payment getSavedPayment() {
                return savedPayment;
            }
        }

        InMemoryPaymentRepository repository = new InMemoryPaymentRepository();

        PaymentService service = new PaymentService(repository);

        CreatePaymentCommand command = new CreatePaymentCommand(
                "source-account",
                "destination-account",
                new BigDecimal("100"),
                Currency.EUR,
                "idempotency-key-123"
        );

        Payment payment = service.createPayment(command);

        assertNotNull(repository.getSavedPayment());

        assertEquals(payment.id(), repository.getSavedPayment().id());
    }

    @Test
    void shouldRejectNullPaymentRepository() {
        assertThrows(NullPointerException.class,
                () -> new PaymentService(null));
    }

}