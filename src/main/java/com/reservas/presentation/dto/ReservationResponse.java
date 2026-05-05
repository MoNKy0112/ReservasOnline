package com.reservas.presentation.dto;

import com.reservas.domain.model.ReservationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ReservationResponse(
        UUID id,
        UUID resourceId,
        String resourceName,
        UUID userId,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        ReservationStatus status,
        MoneyResponse totalPrice,
        Instant expiresAt,
        Instant createdAt
) {
    public record MoneyResponse(BigDecimal amount, String currency) {}
}
