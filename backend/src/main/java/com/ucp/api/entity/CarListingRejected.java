package com.ucp.api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a rejected car listing with reason for rejection
 */
@Entity
@Table(name = "car_listings_rejected")
public class CarListingRejected {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingestion_run_id", nullable = false)
    private IngestionRun ingestionRun;

    @Column(nullable = false, length = 100)
    private String sourceName;

    @Column(length = 120)
    private String sourceListingId;

    @Column(nullable = false, length = 160)
    private String rejectReason;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payloadJson;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public CarListingRejected() {}

    public CarListingRejected(IngestionRun ingestionRun, String sourceName, String rejectReason, String payloadJson) {
        this.ingestionRun = ingestionRun;
        this.sourceName = sourceName;
        this.rejectReason = rejectReason;
        this.payloadJson = payloadJson;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public IngestionRun getIngestionRun() {
        return ingestionRun;
    }

    public void setIngestionRun(IngestionRun ingestionRun) {
        this.ingestionRun = ingestionRun;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getSourceListingId() {
        return sourceListingId;
    }

    public void setSourceListingId(String sourceListingId) {
        this.sourceListingId = sourceListingId;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public void setPayloadJson(String payloadJson) {
        this.payloadJson = payloadJson;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
