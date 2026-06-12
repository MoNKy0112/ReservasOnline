package com.reservas.domain.repository;

import com.reservas.domain.model.Payment;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {
    Optional<Payment> findById(UUID id);
    Optional<Payment> findByProviderReference(String providerReference);
    Optional<Payment> findByReservationId(UUID reservationId);
    Payment save(Payment payment);
}
