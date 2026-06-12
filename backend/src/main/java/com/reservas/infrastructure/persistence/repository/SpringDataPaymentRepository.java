package com.reservas.infrastructure.persistence.repository;

import com.reservas.infrastructure.persistence.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataPaymentRepository extends JpaRepository<PaymentEntity, UUID> {
    Optional<PaymentEntity> findByProviderReference(String providerReference);
    Optional<PaymentEntity> findByReservationId(UUID reservationId);
}
