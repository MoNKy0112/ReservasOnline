package com.reservas.infrastructure.persistence.repository;

import com.reservas.domain.model.Money;
import com.reservas.domain.model.Reservation;
import com.reservas.domain.model.ReservationStatus;
import com.reservas.domain.repository.ReservationRepository;
import com.reservas.infrastructure.persistence.entity.ReservationEntity;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaReservationRepository implements ReservationRepository {

    private final SpringDataReservationRepository springData;

    public JpaReservationRepository(SpringDataReservationRepository springData) {
        this.springData = springData;
    }

    @Override
    public Optional<Reservation> findById(UUID id) {
        return springData.findById(id).map(this::toDomain);
    }

    @Override
    public List<Reservation> findByUserId(UUID userId) {
        return springData.findByUserId(userId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Reservation> findByResourceIdAndDate(UUID resourceId, LocalDate date) {
        return springData.findByResourceIdAndDate(resourceId, date).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Reservation> findByResourceIdAndStatus(UUID resourceId, ReservationStatus status) {
        return springData.findByResourceIdAndStatus(resourceId, status).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Reservation> findAllByStatus(ReservationStatus status) {
        return springData.findAllByStatus(status).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Reservation> findByResourceIdAndDateAfter(UUID resourceId, LocalDate date) {
        return springData.findByResourceIdAndDateAfter(resourceId, date).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Reservation> findAll() {
        return springData.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public Reservation save(Reservation reservation) {
        return toDomain(springData.save(fromDomain(reservation)));
    }

    private Reservation toDomain(ReservationEntity entity) {
        Reservation r = new Reservation();
        r.setId(entity.getId());
        r.setUserId(entity.getUserId());
        r.setResourceId(entity.getResourceId());
        r.setDate(entity.getDate());
        r.setStartTime(entity.getStartTime());
        r.setEndTime(entity.getEndTime());
        r.setStatus(entity.getStatus());
        r.setTotalPrice(new Money(entity.getTotalPriceAmount(), entity.getTotalPriceCurrency()));
        r.setCreatedAt(entity.getCreatedAt());
        r.setExpiresAt(entity.getExpiresAt());
        return r;
    }

    private ReservationEntity fromDomain(Reservation r) {
        ReservationEntity entity = new ReservationEntity();
        entity.setId(r.getId());
        entity.setUserId(r.getUserId());
        entity.setResourceId(r.getResourceId());
        entity.setDate(r.getDate());
        entity.setStartTime(r.getStartTime());
        entity.setEndTime(r.getEndTime());
        entity.setStatus(r.getStatus());
        entity.setTotalPriceAmount(r.getTotalPrice().amount());
        entity.setTotalPriceCurrency(r.getTotalPrice().currency());
        entity.setCreatedAt(r.getCreatedAt());
        entity.setExpiresAt(r.getExpiresAt());
        return entity;
    }
}
