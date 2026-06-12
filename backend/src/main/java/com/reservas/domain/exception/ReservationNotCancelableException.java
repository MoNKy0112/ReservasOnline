package com.reservas.domain.exception;

public class ReservationNotCancelableException extends DomainException {
    public ReservationNotCancelableException() {
        super("RESERVATION_NOT_CANCELABLE", "Solo se pueden cancelar reservas confirmadas");
    }
}
