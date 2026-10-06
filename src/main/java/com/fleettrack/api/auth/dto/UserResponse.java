package com.fleettrack.api.auth.dto;

public record UserResponse(
        String id,
        String email,
        String organizationId,
        String role
) {
}