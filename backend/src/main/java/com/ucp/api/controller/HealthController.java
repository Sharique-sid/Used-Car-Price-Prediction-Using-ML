package com.ucp.api.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/health")
@CrossOrigin(origins = "*")
public class HealthController {


    private final RestClient restClient;

    public HealthController(RestClient.Builder builder, @Value("${inference.base-url}") String inferenceBaseUrl) {
        this.restClient = builder.baseUrl(inferenceBaseUrl).build();
    }

    @GetMapping
    public Map<String, String> health() {
        // Ping in a background thread so we don't block the health check while the service wakes up
        new Thread(() -> {
            try {
                restClient.get().uri("/health").retrieve().toBodilessEntity();
            } catch (Exception ignored) {
            }
        }).start();
        return Map.of("status", "UP");
    }
}
