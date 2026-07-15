package com.reservas.application.service;

import com.reservas.domain.exception.*;
import com.reservas.domain.model.*;
import com.reservas.domain.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final ScheduleBlockRepository scheduleBlockRepository;
    private final ResourceConfigRepository configRepository;
    private final ResourceScheduleRepository scheduleRepository;

    public ReservationService(ReservationRepository reservationRepository,
            ResourceRepository resourceRepository, ScheduleBlockRepository scheduleBlockRepository,
            ResourceConfigRepository configRepository,
            ResourceScheduleRepository scheduleRepository) {
        this.reservationRepository = reservationRepository;
        this.resourceRepository = resourceRepository;
        this.scheduleBlockRepository = scheduleBlockRepository;
        this.configRepository = configRepository;
        this.scheduleRepository = scheduleRepository;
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
        // Reservation.validateMaxDuration(startTime, endTime);
        validateAvailability(resourceId, date, startTime, endTime);

        int hours = (int) Duration.between(startTime, endTime).toHours();
        Money totalPrice = resource.getPricePerSlot().multiply(Math.max(1, hours));

        Reservation reservation =
                Reservation.create(userId, resourceId, date, startTime, endTime, totalPrice);
        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public Reservation getReservation(UUID id) {
        return reservationRepository.findById(id).orElseThrow(
                () -> new DomainException("RESERVATION_NOT_FOUND", "Reservation not found"));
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
        Reservation reservation = reservationRepository.findById(reservationId).orElseThrow(
                () -> new DomainException("RESERVATION_NOT_FOUND", "Reservation not found"));

        if (!reservation.getUserId().equals(userId)) {
            throw new DomainException("UNAUTHORIZED", "You can only cancel your own reservations");
        }

        if (reservation.getStatus() != ReservationStatus.CONFIRMED
                && reservation.getStatus() != ReservationStatus.PENDING_PAYMENT) {
            throw new ReservationNotCancelableException();
        }

        reservation.cancel();
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void expirePendingReservations() {
        List<Reservation> pending =
                reservationRepository.findAllByStatus(ReservationStatus.PENDING_PAYMENT);
        pending.stream().filter(Reservation::isExpired).forEach(r -> {
            r.expire();
            reservationRepository.save(r);
        });
    }

    private void validateAvailability(UUID resourceId, LocalDate date, LocalTime start,
            LocalTime end) {
        ResourceConfig config = configRepository.findByResourceId(resourceId).orElseThrow(
                () -> new ResourceNotAvailableException("Resource has no schedule configured"));

        DayOfWeek dow = date.getDayOfWeek();
        ResourceSchedule schedule = scheduleRepository.findByResourceIdAndDayOfWeek(resourceId, dow)
                .orElseThrow(() -> new ResourceNotAvailableException(
                        "Resource is not available on this day"));

        if (schedule.isClosed()) {
            throw new ResourceNotAvailableException("Resource is closed on this day");
        }

        if (start.isBefore(schedule.getOpenTime()) || end.isAfter(schedule.getCloseTime())) {
            throw new ResourceNotAvailableException("Requested time is outside operating hours");
        }

        long minutesSinceOpen = Duration.between(schedule.getOpenTime(), start).toMinutes();
        if (minutesSinceOpen % config.getSlotDurationMinutes() != 0) {
            throw new ResourceNotAvailableException("Start time does not align to slot boundaries");
        }

        long durationMinutes = Duration.between(start, end).toMinutes();
        if (durationMinutes % config.getSlotDurationMinutes() != 0) {
            throw new ResourceNotAvailableException("Duration must be a multiple of slot duration");
        }

        List<Reservation> existing = reservationRepository.findByResourceIdAndDate(resourceId, date)
                .stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED
                        || (r.getStatus() == ReservationStatus.PENDING_PAYMENT && !r.isExpired()))
                .toList();

        List<ScheduleBlock> blocks =
                scheduleBlockRepository.findByResourceIdAndDate(resourceId, date);

        LocalTime slotStart = start;
        while (slotStart.isBefore(end)) {
            LocalTime slotEnd = slotStart.plusMinutes(config.getSlotDurationMinutes());
            LocalTime effectiveEnd = slotEnd.isAfter(end) ? end : slotEnd;

            for (Reservation r : existing) {
                if (r.overlapsWith(date, slotStart, effectiveEnd)) {
                    throw new ResourceNotAvailableException(
                            "Resource not available from " + slotStart + " to " + effectiveEnd);
                }
            }

            for (ScheduleBlock b : blocks) {
                if (b.overlapsWith(date, slotStart, effectiveEnd)) {
                    throw new ResourceNotAvailableException(
                            "Resource is blocked from " + slotStart + " to " + effectiveEnd);
                }
            }

            slotStart = effectiveEnd;
        }
    }
}
