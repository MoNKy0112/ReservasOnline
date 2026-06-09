package com.reservas.presentation.dto;

import java.time.LocalTime;
import java.util.List;

public record AvailabilityResponse(
        String resourceId,
        String date,
        List<SlotInfo> slots
) {
    public record SlotInfo(
            LocalTime startTime,
            LocalTime endTime,
            String status,
            String reason
    ) {}
}
