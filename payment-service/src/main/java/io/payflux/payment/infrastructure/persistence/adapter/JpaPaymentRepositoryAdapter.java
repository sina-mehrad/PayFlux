package io.payflux.payment.infrastructure.persistence.adapter;

import io.payflux.payment.application.exception.PaymentConcurrencyException;
import io.payflux.payment.application.port.out.PaymentRepository;
import io.payflux.payment.application.port.out.model.VersionedPayment;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;
import io.payflux.payment.infrastructure.persistence.entity.PaymentEntity;
import io.payflux.payment.infrastructure.persistence.mapper.PaymentMapper;
import io.payflux.payment.infrastructure.persistence.repository.JpaPaymentRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional
    public Payment saveIfAbsent(Payment payment) {
        Objects.requireNonNull(payment, "Payment must not be null");

        PaymentEntity entity = paymentMapper.toEntity(payment);

        int inserted = jpaPaymentRepository.insertIfAbsent(
                entity.getId(),
                entity.getSourceAccountId(),
                entity.getDestinationAccountId(),
                entity.getAmount(),
                entity.getCurrency().name(),
                entity.getIdempotencyKey(),
                entity.getCreatedAt(),
                entity.getStatus().name());

        if (inserted == 1) {
            return payment;
        }

        return jpaPaymentRepository
                .findByIdempotencyKey(payment.idempotencyKey())
                .map(paymentMapper::toDomain)
                .orElseThrow(() -> new IllegalStateException("Payment already existed but could not be loaded"));

    }

    @Override
    public Optional<Payment> findById(PaymentId paymentId) {
        Objects.requireNonNull(paymentId, "Payment id must not be null");

        return jpaPaymentRepository
                .findById(paymentId.value())
                .map(paymentMapper::toDomain);
    }

    @Override
    public Optional<VersionedPayment> findWithVersionById(PaymentId paymentId) {
        Objects.requireNonNull(paymentId, "Payment id must not be null");

        return jpaPaymentRepository
                .findById(paymentId.value())
                .map(entity ->
                        new VersionedPayment(paymentMapper.toDomain(entity), entity.getVersion()));
    }

    @Override
    @Transactional
    public VersionedPayment update(VersionedPayment versionedPayment) {
        Objects.requireNonNull(versionedPayment, "Versioned payment must not be null");

        try {
            PaymentEntity entity = paymentMapper.toEntity(versionedPayment);

            PaymentEntity updatedEntity = jpaPaymentRepository.saveAndFlush(entity);

            return new VersionedPayment(paymentMapper.toDomain(updatedEntity), updatedEntity.getVersion());
        } catch (OptimisticLockingFailureException e) {
            throw new PaymentConcurrencyException(versionedPayment.payment().id());
        }
    }

}