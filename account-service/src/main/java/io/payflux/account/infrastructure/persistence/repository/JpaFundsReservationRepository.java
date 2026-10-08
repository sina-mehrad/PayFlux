package io.payflux.account.infrastructure.persistence.repository;

import io.payflux.account.infrastructure.persistence.entity.FundsReservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface JpaFundsReservationRepository extends JpaRepository<FundsReservationEntity, UUID> {

    Optional<FundsReservationEntity> findByPaymentReference(String paymentReference);

    @Modifying
    @Query(value = """
            INSERT INTO funds_reservations(id,
                                           account_id,
                                           payment_reference,
                                           currency,
                                           amount,
                                           status)
            VALUES (:id,
                    :accountId,
                    :paymentReference,
                    :currency,
                    :amount,
                    :status)
            ON CONFLICT (payment_reference) DO NOTHING
            """,
            nativeQuery = true)
    int insertIfAbsent(@Param("id") UUID id,
                       @Param("accountId") String accountId,
                       @Param("paymentReference") String paymentReference,
                       @Param("currency") String currency,
                       @Param("amount") BigDecimal amount,
                       @Param("status") String status);

}