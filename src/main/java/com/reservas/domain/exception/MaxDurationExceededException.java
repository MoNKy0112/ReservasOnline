package com.reservas.domain.exception;

public class MaxDurationExceededException extends DomainException {
    public MaxDurationExceededException() {
        super("MAX_DURATION_EXCEEDED", "No se puede reservar más de 2 horas consecutivas");
    }
}
