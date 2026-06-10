package com.ucp.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO for ingesting normalized car listings from external sources
 */
public class IngestionRequest {
    @JsonProperty("source_name")
    private String sourceName;

    @JsonProperty("listings")
    private List<CarListingDto> listings;

    @JsonProperty("failed_listings")
    private List<FailedListingDto> failedListings;

    @JsonProperty("ingestion_timestamp")
    private String ingestionTimestamp;

    // Getters and Setters
    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public List<CarListingDto> getListings() {
        return listings;
    }

    public void setListings(List<CarListingDto> listings) {
        this.listings = listings;
    }

    public List<FailedListingDto> getFailedListings() {
        return failedListings;
    }

    public void setFailedListings(List<FailedListingDto> failedListings) {
        this.failedListings = failedListings;
    }

    public String getIngestionTimestamp() {
        return ingestionTimestamp;
    }

    public void setIngestionTimestamp(String ingestionTimestamp) {
        this.ingestionTimestamp = ingestionTimestamp;
    }
}
