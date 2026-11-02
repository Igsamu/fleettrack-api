package com.fleettrack.api.vehicle.dto;

public record VehicleResponse(
        String id,
        String plate,
        String country,
        String make,
        String model,
        Integer displacementCc,
        String vin
) {
}