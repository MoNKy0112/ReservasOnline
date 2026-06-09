package com.reservas.presentation.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EPaycoSessionRequest(
        String checkout_version,
        String name,
        String currency,
        double amount,
        String response,
        String confirmation
) {}
