package io.payflux.payment.infrastructure.persistence.repository;

import io.payflux.payment.infrastructure.persistence.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface JpaPaymentRepository extends JpaRepository<PaymentEntity, UUID> {

    Optional<PaymentEntity> findByIdempotencyKey(String idempotencyKey);

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO payments (id,
                                  source_account_id,
                                  destination_account_id,
                                  amount,
                                  currency,
                                  idempotency_key,
                                  created_at,
                                  status)
            VALUES (:id,
                    :sourceAccountId,
                    :destinationAccountId,
                    :amount,
                    :currency,
                    :idempotencyKey,
                    :createdAt,
                    :status)
            ON CONFLICT (idempotency_key) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(@Param("id") UUID id,
                       @Param("sourceAccountId") String sourceAccountId,
                       @Param("destinationAccountId") String destinationAccountId,
                       @Param("amount") BigDecimal amount,
                       @Param("currency") String currency,
                       @Param("idempotencyKey") String idempotencyKey,
                       @Param("createdAt") Instant createdAt,
                       @Param("status") String status);

}