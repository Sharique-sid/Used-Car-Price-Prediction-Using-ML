package com.ucp.api.service;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.ucp.api.dto.InferenceResponse;
import com.ucp.api.dto.PredictionRequest;
import com.ucp.api.dto.PredictionResponse;
import com.ucp.api.entity.PredictionLog;
import com.ucp.api.repository.PredictionLogRepository;

@Service
public class PredictionService {

    private final InferenceClientService inferenceClientService;
    private final PredictionLogRepository predictionLogRepository;
    private final ExplanationService explanationService;

    public PredictionService(InferenceClientService inferenceClientService,
            PredictionLogRepository predictionLogRepository,
            ExplanationService explanationService) {
        this.inferenceClientService = inferenceClientService;
        this.predictionLogRepository = predictionLogRepository;
        this.explanationService = explanationService;
    }

    public PredictionResponse predict(PredictionRequest request) {
        InferenceResponse inference = inferenceClientService.predict(request);
        String explanation = explanationService.buildExplanation(request, inference);

        PredictionLog log = new PredictionLog();
        log.setCreatedAt(Instant.now());
        log.setBrand(request.brand());
        log.setModel(request.model());
        log.setYear(request.year());
        log.setKilometersDriven(request.kilometersDriven());
        log.setFuelType(request.fuelType());
        log.setTransmission(request.transmission());
        log.setOwners(request.owners());
        log.setLocation(request.location());
        log.setPredictedPrice(inference.predictedPrice());
        log.setMinPrice(inference.minPrice());
        log.setMaxPrice(inference.maxPrice());
        log.setConfidence(inference.confidence());
        log.setModelVersion(inference.modelVersion());
        log.setExplanation(explanation);
        predictionLogRepository.save(log);

        return new PredictionResponse(
                inference.predictedPrice(),
                inference.minPrice(),
                inference.maxPrice(),
                inference.confidence(),
                inference.modelVersion(),
                explanation
        );
    }
}
