package com.reservas.presentation.dto;

import com.reservas.domain.model.RemainderPolicy;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public record UpdateResourceConfigRequest(
        Integer slotDurationMinutes,
        RemainderPolicy remainderPolicy,
        List<ScheduleEntry> weeklySchedule
) {
    public record ScheduleEntry(
            DayOfWeek dayOfWeek,
            LocalTime openTime,
            LocalTime closeTime,
            boolean closed
    ) {}
}
