package com.reservas.presentation.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EPaycoSessionRequest(String checkout_version, String name, String currency,
                double amount, String response, String confirmation, String invoice,
                String description, @JsonProperty("test") boolean test) {
}
