package com.ucp.api.dto;

public record PredictionResponse(
        double predictedPrice,
        double minPrice,
        double maxPrice,
        double confidence,
        String modelVersion,
        String explanation
) {
}
