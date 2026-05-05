package com.reservas.presentation.dto;

import com.reservas.domain.model.BlockReason;
import com.reservas.domain.model.Money;
import com.reservas.domain.model.PaymentProvider;
import com.reservas.domain.model.ResourceConfig;
import com.reservas.domain.model.ResourceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record CreateReservationRequest(
        @NotNull UUID resourceId,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime
) {}
