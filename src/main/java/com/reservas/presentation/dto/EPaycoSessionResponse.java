package com.reservas.presentation.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EPaycoSessionResponse(
        boolean success,
        String titleResponse,
        String textResponse,
        String lastAction,
        SessionData data
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SessionData(String sessionId, String token) {}
}
