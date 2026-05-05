package com.reservas.presentation.dto;

import com.reservas.domain.model.PaymentProvider;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreatePaymentRequest(
        @NotNull UUID reservationId,
        @NotNull PaymentProvider provider,
        @Email String customerEmail
) {}
