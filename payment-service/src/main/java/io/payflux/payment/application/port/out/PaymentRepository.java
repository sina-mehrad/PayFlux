package io.payflux.payment.application.port.out;

import io.payflux.payment.application.port.out.model.VersionedPayment;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;

import java.util.Optional;

public interface PaymentRepository {

    Payment save(Payment payment);

    Payment saveIfAbsent(Payment payment);

    Optional<Payment> findById(PaymentId paymentId);

    Optional<VersionedPayment> findWithVersionById(PaymentId paymentId);

    VersionedPayment update(VersionedPayment versionedPayment);

}