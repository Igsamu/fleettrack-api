package com.fleettrack.api.vehicle.dto;

public record PlateLookupResponse(
        String status,
        VehicleResponse vehicle
) {
}