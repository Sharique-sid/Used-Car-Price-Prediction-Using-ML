package com.ucp.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for ingestion response
 */
public class IngestionResponse {
    @JsonProperty("success")
    private boolean success;

    @JsonProperty("message")
    private String message;

    @JsonProperty("ingestion_run_id")
    private Long ingestionRunId;

    @JsonProperty("raw_count")
    private Integer rawCount;

    @JsonProperty("curated_count")
    private Integer curatedCount;

    @JsonProperty("rejected_count")
    private Integer rejectedCount;

    public IngestionResponse(boolean success, String message, Long ingestionRunId, 
                            Integer rawCount, Integer curatedCount, Integer rejectedCount) {
        this.success = success;
        this.message = message;
        this.ingestionRunId = ingestionRunId;
        this.rawCount = rawCount;
        this.curatedCount = curatedCount;
        this.rejectedCount = rejectedCount;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getIngestionRunId() {
        return ingestionRunId;
    }

    public void setIngestionRunId(Long ingestionRunId) {
        this.ingestionRunId = ingestionRunId;
    }

    public Integer getRawCount() {
        return rawCount;
    }

    public void setRawCount(Integer rawCount) {
        this.rawCount = rawCount;
    }

    public Integer getCuratedCount() {
        return curatedCount;
    }

    public void setCuratedCount(Integer curatedCount) {
        this.curatedCount = curatedCount;
    }

    public Integer getRejectedCount() {
        return rejectedCount;
    }

    public void setRejectedCount(Integer rejectedCount) {
        this.rejectedCount = rejectedCount;
    }
}
