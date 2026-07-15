package com.reservas.presentation.dto;

import com.reservas.domain.model.ResourceType;

import java.math.BigDecimal;

public record UpdateResourceRequest(
        String name,
        String description,
        ResourceType type,
        MoneyRequest pricePerSlot
) {
    public record MoneyRequest(BigDecimal amount, String currency) {}
}
