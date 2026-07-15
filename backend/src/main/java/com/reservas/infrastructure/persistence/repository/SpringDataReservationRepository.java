package com.reservas.infrastructure.persistence.repository;

import com.reservas.infrastructure.persistence.entity.ReservationEntity;
import com.reservas.domain.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SpringDataReservationRepository extends JpaRepository<ReservationEntity, UUID> {
    List<ReservationEntity> findByUserId(UUID userId);
    List<ReservationEntity> findByResourceIdAndDate(UUID resourceId, LocalDate date);
    List<ReservationEntity> findByResourceIdAndStatus(UUID resourceId, ReservationStatus status);
    List<ReservationEntity> findAllByStatus(ReservationStatus status);
    List<ReservationEntity> findByResourceIdAndDateAfter(UUID resourceId, LocalDate date);
}
