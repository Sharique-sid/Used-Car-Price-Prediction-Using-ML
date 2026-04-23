package com.ucp.api.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import com.ucp.api.dto.InferenceResponse;
import com.ucp.api.dto.PredictionRequest;

@Service
public class ExplanationService {

    private final ObjectProvider<ChatClient.Builder> chatClientBuilderProvider;

    public ExplanationService(ObjectProvider<ChatClient.Builder> chatClientBuilderProvider) {
        this.chatClientBuilderProvider = chatClientBuilderProvider;
    }

    public String buildExplanation(PredictionRequest request, InferenceResponse response) {
        ChatClient.Builder builder = chatClientBuilderProvider.getIfAvailable();

        if (builder == null) {
            return fallbackExplanation(request, response);
        }

        try {
            String prompt = "You are an automotive pricing assistant. Summarize in 2 lines why this car has the predicted price. "
                    + "Brand=" + request.brand() + ", Model=" + request.model() + ", Year=" + request.year()
                    + ", Km=" + request.kilometersDriven() + ", Fuel=" + request.fuelType()
                    + ", Transmission=" + request.transmission() + ", Owners=" + request.owners()
                    + ", PredictedPriceINR=" + Math.round(response.predictedPrice()) + ". "
                    + "Keep it practical and neutral.";

            return builder.build().prompt(prompt).call().content();
        } catch (Exception ex) {
            return fallbackExplanation(request, response);
        }
    }

    private String fallbackExplanation(PredictionRequest request, InferenceResponse response) {
        return "Price estimate reflects car age, kilometers driven, owner history, and current demand for "
                + request.brand() + " " + request.model() + ". Confidence is "
                + Math.round(response.confidence() * 100) + "% for this listing profile.";
    }
}
