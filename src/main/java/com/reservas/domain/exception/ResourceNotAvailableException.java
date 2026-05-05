package com.reservas.domain.exception;

public class ResourceNotAvailableException extends DomainException {
    public ResourceNotAvailableException(String message) {
        super("RESOURCE_NOT_AVAILABLE", message);
    }
}
