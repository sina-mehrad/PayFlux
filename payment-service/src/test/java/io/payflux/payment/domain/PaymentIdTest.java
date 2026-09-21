package io.payflux.payment.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PaymentIdTest {

    @Test
    void shouldRejectNullValue() {
        assertThrows(NullPointerException.class,
                () -> new PaymentId(null));
    }

    @Test
    void shouldGeneratePaymentId() {
        PaymentId paymentId = PaymentId.generate();

        assertNotNull(paymentId.value());
    }

}