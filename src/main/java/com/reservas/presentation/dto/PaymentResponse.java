package com.reservas.presentation.dto;

import com.reservas.domain.model.PaymentStatus;

import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID reservationId,
        String provider,
        String providerReference,
        MoneyResponse amount,
        PaymentStatus status,
        Instant paidAt,
        Instant createdAt
) {
    public record MoneyResponse(java.math.BigDecimal amount, String currency) {}
}
