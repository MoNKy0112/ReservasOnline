package com.reservas.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public class Reservation {

    // analizar si tiene sentido esta restricción de duración máxima, ya que podría limitar la
    // flexibilidad de las reservas
    // private static final int MAX_RESERVATION_HOURS = 2;
    private static final int MIN_ADVANCE_HOURS = 1;

    private UUID id;
    private UUID userId;
    private UUID resourceId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private ReservationStatus status;
    private Money totalPrice;
    private Instant createdAt;
    private Instant expiresAt;

    public Reservation() {}

    public Reservation(UUID userId, UUID resourceId, LocalDate date, LocalTime startTime,
            LocalTime endTime, Money totalPrice) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.resourceId = resourceId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = ReservationStatus.PENDING_PAYMENT;
        this.totalPrice = totalPrice;
        this.createdAt = Instant.now();
        this.expiresAt = this.createdAt.plus(Duration.ofMinutes(15));
    }

    public static Reservation create(UUID userId, UUID resourceId, LocalDate date,
            LocalTime startTime, LocalTime endTime, Money totalPrice) {
        return new Reservation(userId, resourceId, date, startTime, endTime, totalPrice);
    }

    public void confirm() {
        if (this.status != ReservationStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Only pending reservations can be confirmed");
        }
        this.status = ReservationStatus.CONFIRMED;
    }

    public void cancel() {
        if (this.status != ReservationStatus.CONFIRMED
                && this.status != ReservationStatus.PENDING_PAYMENT) {
            throw new IllegalStateException(
                    "Only confirmed or pending reservations can be cancelled");
        }
        this.status = ReservationStatus.CANCELLED;
    }

    public void expire() {
        if (this.status == ReservationStatus.PENDING_PAYMENT) {
            this.status = ReservationStatus.EXPIRED;
        }
    }

    public boolean isExpired() {
        return this.status == ReservationStatus.PENDING_PAYMENT
                && Instant.now().isAfter(this.expiresAt);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getResourceId() {
        return resourceId;
    }

    public void setResourceId(UUID resourceId) {
        this.resourceId = resourceId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Money totalPrice) {
        this.totalPrice = totalPrice;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean overlapsWith(LocalDate otherDate, LocalTime otherStart, LocalTime otherEnd) {
        if (!this.date.equals(otherDate))
            return false;
        return this.startTime.isBefore(otherEnd) && otherStart.isBefore(this.endTime);
    }

    public Duration getDuration() {
        return Duration.between(startTime, endTime);
    }

    public static void validateAdvanceTime(LocalDate date, LocalTime startTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reservationDateTime = LocalDateTime.of(date, startTime);

        if (reservationDateTime.isBefore(now.plusHours(MIN_ADVANCE_HOURS))) {
            throw new com.reservas.domain.exception.MinimumAdvanceNotMetException();
        }
    }

    // quitar esta restricción de duración máxima para permitir reservas de más de 2 horas
    // public static void validateMaxDuration(LocalTime startTime, LocalTime endTime) {
    // Duration duration = Duration.between(startTime, endTime);
    // if (duration.toHours() > MAX_RESERVATION_HOURS) {
    // throw new com.reservas.domain.exception.MaxDurationExceededException();
    // }
    // }
}
