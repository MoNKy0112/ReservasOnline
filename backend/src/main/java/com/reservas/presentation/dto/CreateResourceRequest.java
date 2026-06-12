package com.reservas.presentation.dto;

import com.reservas.domain.model.BlockReason;
import com.reservas.domain.model.ResourceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record CreateResourceRequest(
        @NotBlank String name,
        String description,
        @NotNull ResourceType type,
        @NotNull MoneyRequest pricePerSlot,
        @Valid ResourceConfigRequest config
) {
    public record MoneyRequest(BigDecimal amount, String currency) {}
    public record ResourceConfigRequest(
            LocalTime minTime,
            LocalTime maxTime,
            Integer slotDurationMinutes,
            Boolean autoGenerateSlots,
            Integer generateDaysAhead
    ) {}
}
