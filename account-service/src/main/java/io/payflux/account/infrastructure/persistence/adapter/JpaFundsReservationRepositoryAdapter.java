package io.payflux.account.infrastructure.persistence.adapter;

import io.payflux.account.application.port.out.FundsReservationRepository;
import io.payflux.account.application.port.out.model.FundsReservationClaim;
import io.payflux.account.domain.reservation.FundsReservation;
import io.payflux.account.infrastructure.persistence.entity.FundsReservationEntity;
import io.payflux.account.infrastructure.persistence.mapper.FundsReservationMapper;
import io.payflux.account.infrastructure.persistence.repository.JpaFundsReservationRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Repository
public class JpaFundsReservationRepositoryAdapter implements FundsReservationRepository {

    private final JpaFundsReservationRepository jpaFundsReservationRepository;
    private final FundsReservationMapper fundsReservationMapper;

    public JpaFundsReservationRepositoryAdapter(JpaFundsReservationRepository jpaFundsReservationRepository,
                                                FundsReservationMapper fundsReservationMapper) {
        this.jpaFundsReservationRepository = Objects
                .requireNonNull(jpaFundsReservationRepository, "JPA funds reservation repository must not be null");

        this.fundsReservationMapper = Objects
                .requireNonNull(fundsReservationMapper, "Funds reservation mapper must not be null");
    }

    @Override
    public FundsReservation save(FundsReservation reservation) {
        Objects.requireNonNull(reservation, "Funds reservation must not be null");

        FundsReservationEntity entity = fundsReservationMapper.toEntity(reservation);

        FundsReservationEntity savedEntity = jpaFundsReservationRepository.save(entity);

        return fundsReservationMapper.toDomain(savedEntity);
    }

    @Override
    @Transactional
    public FundsReservationClaim saveIfAbsent(FundsReservation reservation) {
        Objects.requireNonNull(reservation, "Funds reservation must not be null");

        FundsReservationEntity entity = fundsReservationMapper.toEntity(reservation);

        int inserted = jpaFundsReservationRepository.insertIfAbsent(
                entity.getId(),
                entity.getAccountId(),
                entity.getPaymentReference(),
                entity.getCurrency().name(),
                entity.getAmount(),
                entity.getStatus().name());

        if (inserted == 1) {
            return FundsReservationClaim.created(reservation);
        }

        FundsReservation existingReservation = jpaFundsReservationRepository
                .findByPaymentReference(reservation.paymentReference())
                .map(fundsReservationMapper::toDomain)
                .orElseThrow(() -> new IllegalStateException("Funds reservation already existed but could not be loaded"));

        return FundsReservationClaim.existing(existingReservation);
    }

    @Override
    public Optional<FundsReservation> findByPaymentReference(String paymentReference) {
        Objects.requireNonNull(paymentReference, "Payment reference must not be null");

        return jpaFundsReservationRepository
                .findByPaymentReference(paymentReference)
                .map(fundsReservationMapper::toDomain);
    }

}