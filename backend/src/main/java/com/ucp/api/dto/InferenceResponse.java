package com.ucp.api.dto;

public record InferenceResponse(
        double predictedPrice,
        double minPrice,
        double maxPrice,
        double confidence,
        String modelVersion
) {
}
