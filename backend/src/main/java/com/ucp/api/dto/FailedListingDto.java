package com.ucp.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * DTO for failed/rejected listings
 */
public class FailedListingDto {
    @JsonProperty("reason")
    private String reason;

    @JsonProperty("raw_data")
    private Map<String, Object> rawData;

    // Getters and Setters
    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Map<String, Object> getRawData() {
        return rawData;
    }

    public void setRawData(Map<String, Object> rawData) {
        this.rawData = rawData;
    }
}
