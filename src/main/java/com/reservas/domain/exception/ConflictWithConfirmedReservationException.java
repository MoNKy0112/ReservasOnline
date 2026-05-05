package com.reservas.domain.exception;

public class ConflictWithConfirmedReservationException extends DomainException {
    public ConflictWithConfirmedReservationException(String message) {
        super("CONFLICT_WITH_CONFIRMED_RESERVATION", message);
    }
}
