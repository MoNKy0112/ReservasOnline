package com.reservas.domain.exception;

public class InvalidReservationForPaymentException extends DomainException {
    public InvalidReservationForPaymentException() {
        super("INVALID_RESERVATION_FOR_PAYMENT", "La reserva no está en estado pendiente de pago");
    }
}
