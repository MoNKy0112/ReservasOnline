package com.reservas.application.service;

import com.reservas.domain.exception.*;
import com.reservas.domain.model.*;
import com.reservas.domain.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final ScheduleBlockRepository scheduleBlockRepository;
    private final TimeSlotRepository timeSlotRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              ResourceRepository resourceRepository,
                              ScheduleBlockRepository scheduleBlockRepository,
                              TimeSlotRepository timeSlotRepository) {
        this.reservationRepository = reservationRepository;
        this.resourceRepository = resourceRepository;
        this.scheduleBlockRepository = scheduleBlockRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    @Transactional
    public Reservation createReservation(UUID userId, UUID resourceId, LocalDate date,
                                         LocalTime startTime, LocalTime endTime) {
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new DomainException("RESOURCE_NOT_FOUND", "Resource not found"));

        if (!resource.isActive()) {
            throw new DomainException("RESOURCE_INACTIVE", "Resource is not active");
        }

        Reservation.validateAdvanceTime(date, startTime);
        Reservation.validateMaxDuration(startTime, endTime);
        validateAvailability(resourceId, date, startTime, endTime);

        int hours = (int) java.time.Duration.between(startTime, endTime).toHours();
        Money totalPrice = resource.getPricePerSlot().multiply(Math.max(1, hours));

        Reservation reservation = Reservation.create(userId, resourceId, date, startTime, endTime, totalPrice);
        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public Reservation getReservation(UUID id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new DomainException("RESERVATION_NOT_FOUND", "Reservation not found"));
    }

    @Transactional(readOnly = true)
    public List<Reservation> getUserReservations(UUID userId) {
        return reservationRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Transactional
    public Reservation cancelReservation(UUID reservationId, UUID userId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new DomainException("RESERVATION_NOT_FOUND", "Reservation not found"));

        if (!reservation.getUserId().equals(userId)) {
            throw new DomainException("UNAUTHORIZED", "You can only cancel your own reservations");
        }

        if (reservation.getStatus() != ReservationStatus.CONFIRMED &&
            reservation.getStatus() != ReservationStatus.PENDING_PAYMENT) {
            throw new ReservationNotCancelableException();
        }

        reservation.cancel();
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void expirePendingReservations() {
        List<Reservation> pending = reservationRepository.findAllByStatus(ReservationStatus.PENDING_PAYMENT);
        pending.stream()
                .filter(Reservation::isExpired)
                .forEach(r -> {
                    r.expire();
                    reservationRepository.save(r);
                });
    }

    private void validateAvailability(UUID resourceId, LocalDate date, LocalTime start, LocalTime end) {
        List<Reservation> confirmed = reservationRepository.findByResourceIdAndDate(resourceId, date);
        boolean hasConflict = confirmed.stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED)
                .anyMatch(r -> r.overlapsWith(date, start, end));

        if (hasConflict) {
            throw new ResourceNotAvailableException("Resource is already reserved for the requested time slot");
        }

        List<ScheduleBlock> blocks = scheduleBlockRepository.findByResourceIdAndDate(resourceId, date);
        boolean hasBlock = blocks.stream()
                .anyMatch(b -> b.overlapsWith(date, start, end));

        if (hasBlock) {
            throw new ResourceNotAvailableException("Resource is blocked for the requested time slot");
        }
    }
}
