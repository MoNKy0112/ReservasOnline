package com.reservas.infrastructure.persistence.repository;

import com.reservas.domain.model.Money;
import com.reservas.domain.model.Payment;
import com.reservas.domain.repository.PaymentRepository;
import com.reservas.infrastructure.persistence.entity.PaymentEntity;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaPaymentRepository implements PaymentRepository {

    private final SpringDataPaymentRepository springData;

    public JpaPaymentRepository(SpringDataPaymentRepository springData) {
        this.springData = springData;
    }

    @Override
    public Optional<Payment> findById(UUID id) {
        return springData.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Payment> findByProviderReference(String providerReference) {
        return springData.findByProviderReference(providerReference).map(this::toDomain);
    }

    @Override
    public Optional<Payment> findByReservationId(UUID reservationId) {
        return springData.findByReservationId(reservationId).map(this::toDomain);
    }

    @Override
    public Payment save(Payment payment) {
        return toDomain(springData.save(fromDomain(payment)));
    }

    private Payment toDomain(PaymentEntity entity) {
        Payment p = new Payment();
        p.setId(entity.getId());
        p.setReservationId(entity.getReservationId());
        p.setProvider(entity.getProvider());
        p.setProviderReference(entity.getProviderReference());
        p.setAmount(new Money(entity.getAmount(), entity.getCurrency()));
        p.setCurrency(entity.getCurrency());
        p.setStatus(entity.getStatus());
        p.setPaidAt(entity.getPaidAt());
        p.setCreatedAt(entity.getCreatedAt());
        return p;
    }

    private PaymentEntity fromDomain(Payment p) {
        PaymentEntity entity = new PaymentEntity();
        entity.setId(p.getId());
        entity.setReservationId(p.getReservationId());
        entity.setProvider(p.getProvider());
        entity.setProviderReference(p.getProviderReference());
        entity.setAmount(p.getAmount().amount());
        entity.setCurrency(p.getAmount().currency());
        entity.setStatus(p.getStatus());
        entity.setPaidAt(p.getPaidAt());
        entity.setCreatedAt(p.getCreatedAt());
        return entity;
    }
}
