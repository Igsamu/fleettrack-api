package com.fleettrack.api.vehicle.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateVehicleRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Z0-9ÄÖÜ]{2,12}$")
        String plate,

        @NotBlank
        @Pattern(regexp = "^(ES|PT|DE|FR|GB|IE)$")
        String country,

        @NotBlank @Size(max = 60) String make,

        @NotBlank @Size(max = 80) String model,

        @Min(50) @Max(20000) Integer displacementCc,

        @Pattern(regexp = "^[A-HJ-NPR-Z0-9]{17}$")
        String vin
) {
}