package com.reservas.presentation.dto;

import com.reservas.domain.model.RemainderPolicy;
import com.reservas.domain.model.ResourceType;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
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
        List<ScheduleResponse> schedule,
        Instant createdAt,
        UUID createdBy
) {
    public record ResourceConfigResponse(
            UUID id,
            int slotDurationMinutes,
            RemainderPolicy remainderPolicy
    ) {}
    public record ScheduleResponse(
            DayOfWeek dayOfWeek,
            LocalTime openTime,
            LocalTime closeTime,
            boolean closed
    ) {}
}
