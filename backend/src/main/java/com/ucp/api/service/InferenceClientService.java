package com.ucp.api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.ucp.api.dto.InferenceResponse;
import com.ucp.api.dto.PredictionRequest;

@Service
public class InferenceClientService {

    private final RestClient restClient;

    public InferenceClientService(RestClient.Builder builder, @Value("${inference.base-url}") String inferenceBaseUrl) {
        this.restClient = builder.baseUrl(inferenceBaseUrl).build();
    }

    public InferenceResponse predict(PredictionRequest request) {
        return restClient.post()
                .uri("/predict")
                .body(request)
                .retrieve()
                .body(InferenceResponse.class);
    }
}
