package com.reservas.presentation.dto;

import com.reservas.domain.model.RemainderPolicy;
import com.reservas.domain.model.ResourceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public record CreateResourceRequest(
        @NotBlank String name,
        String description,
        @NotNull ResourceType type,
        @NotNull MoneyRequest pricePerSlot,
        @Valid ScheduleConfigRequest scheduleConfig
) {
    public record MoneyRequest(BigDecimal amount, String currency) {}
    public record ScheduleConfigRequest(
            int slotDurationMinutes,
            RemainderPolicy remainderPolicy,
            @Valid List<ScheduleEntryRequest> weeklySchedule
    ) {}
    public record ScheduleEntryRequest(
            DayOfWeek dayOfWeek,
            LocalTime openTime,
            LocalTime closeTime,
            boolean closed
    ) {}
}
