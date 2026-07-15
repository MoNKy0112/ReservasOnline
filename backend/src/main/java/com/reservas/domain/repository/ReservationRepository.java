package com.reservas.domain.repository;

import com.reservas.domain.model.Reservation;
import com.reservas.domain.model.ReservationStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository {
    Optional<Reservation> findById(UUID id);
    List<Reservation> findByUserId(UUID userId);
    List<Reservation> findByResourceIdAndDate(UUID resourceId, LocalDate date);
    List<Reservation> findByResourceIdAndStatus(UUID resourceId, ReservationStatus status);
    List<Reservation> findByResourceIdAndDateAfter(UUID resourceId, LocalDate date);
    List<Reservation> findAllByStatus(ReservationStatus status);
    List<Reservation> findAll();
    Reservation save(Reservation reservation);
}
