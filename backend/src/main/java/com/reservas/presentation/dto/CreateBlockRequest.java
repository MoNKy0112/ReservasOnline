package com.reservas.presentation.dto;

import com.reservas.domain.model.BlockReason;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateBlockRequest(
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @NotNull BlockReason reason
) {}
