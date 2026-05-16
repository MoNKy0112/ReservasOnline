package com.reservas.presentation.dto;

import java.time.Instant;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String role,
        UserResponse user
) {
    public record UserResponse(
            String id,
            String email,
            String fullName,
            String role,
            Instant createdAt
    ) {}
}
