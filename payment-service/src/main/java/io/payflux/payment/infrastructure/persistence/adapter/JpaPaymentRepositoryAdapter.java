package io.payflux.payment.infrastructure.persistence.adapter;

import io.payflux.payment.application.port.out.PaymentRepository;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;
import io.payflux.payment.infrastructure.persistence.entity.PaymentEntity;
import io.payflux.payment.infrastructure.persistence.mapper.PaymentMapper;
import io.payflux.payment.infrastructure.persistence.repository.JpaPaymentRepository;
import org.springframework.stereotype.Repository;

import java.util.Objects;
import java.util.Optional;

@Repository
public class JpaPaymentRepositoryAdapter implements PaymentRepository {

    private final JpaPaymentRepository jpaPaymentRepository;
    private final PaymentMapper paymentMapper;

    public JpaPaymentRepositoryAdapter(JpaPaymentRepository jpaPaymentRepository, PaymentMapper paymentMapper) {
        this.jpaPaymentRepository = Objects.requireNonNull(jpaPaymentRepository, "JPA payment repository must not be null");
        this.paymentMapper = Objects.requireNonNull(paymentMapper, "Payment mapper must not be null");
    }

    @Override
    public Payment save(Payment payment) {
        Objects.requireNonNull(payment, "Payment must not be null");

        PaymentEntity entity = paymentMapper.toEntity(payment);

        return paymentMapper.toDomain(jpaPaymentRepository.save(entity));
    }

    @Override
    public Optional<Payment> findById(PaymentId paymentId) {
        Objects.requireNonNull(paymentId, "Payment id must not be null");

        return jpaPaymentRepository
                .findById(paymentId.value())
                .map(paymentMapper::toDomain);
    }

}