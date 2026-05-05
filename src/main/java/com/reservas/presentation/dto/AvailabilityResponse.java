package com.reservas.presentation.dto;

import java.util.Map;

public record AvailabilityResponse(
        String resourceId,
        String date,
        Map<String, String> slots
) {}
