package com.ucp.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PredictionRequest(
        @NotBlank String brand,
        @NotBlank String model,
        @NotNull @Min(1995) @Max(2026) Integer year,
        @NotNull @Min(0) Integer kilometersDriven,
        @NotBlank String fuelType,
        @NotBlank String transmission,
        @NotNull @Min(1) @Max(8) Integer owners,
        String location
) {
}
