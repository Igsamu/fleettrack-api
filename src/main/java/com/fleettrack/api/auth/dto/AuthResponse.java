package com.fleettrack.api.auth.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {
}