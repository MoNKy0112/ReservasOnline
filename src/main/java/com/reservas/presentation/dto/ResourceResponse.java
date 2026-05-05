package com.reservas.presentation.dto;

import com.reservas.domain.model.ResourceType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

public record ResourceResponse(
        UUID id,
        String name,
        String description,
        ResourceType type,
        BigDecimal priceAmount,
        String priceCurrency,
        boolean isActive,
        ResourceConfigResponse config,
        Instant createdAt
) {
    public record ResourceConfigResponse(
            UUID id,
            LocalTime minTime,
            LocalTime maxTime,
            int slotDurationMinutes,
            boolean autoGenerateSlots,
            int generateDaysAhead
    ) {}
}
