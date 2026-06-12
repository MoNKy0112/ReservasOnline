package com.reservas.presentation.dto;

import java.time.Instant;
import java.util.UUID;

public record ErrorResponse(
        String error,
        String message,
        Instant timestamp
) {
    public ErrorResponse(String error, String message) {
        this(error, message, Instant.now());
    }
}
