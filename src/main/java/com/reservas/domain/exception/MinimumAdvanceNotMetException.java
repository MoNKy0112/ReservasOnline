package com.reservas.domain.exception;

public class MinimumAdvanceNotMetException extends DomainException {
    public MinimumAdvanceNotMetException() {
        super("MINIMUM_ADVANCE_NOT_MET", "La reserva debe crearse con al menos 1 hora de anticipación");
    }
}
