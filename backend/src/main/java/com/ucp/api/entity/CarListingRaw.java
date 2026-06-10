package com.ucp.api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a raw car listing from an ingestion source
 */
@Entity
@Table(name = "car_listings_raw")
public class CarListingRaw {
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

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payloadJson;

    @Column(nullable = false)
    private LocalDateTime fetchedAt;

    @Column(nullable = false, length = 64)
    private String checksumSha256;

    public CarListingRaw() {}

    public CarListingRaw(IngestionRun ingestionRun, String sourceName, String payloadJson, String checksum) {
        this.ingestionRun = ingestionRun;
        this.sourceName = sourceName;
        this.payloadJson = payloadJson;
        this.checksumSha256 = checksum;
        this.fetchedAt = LocalDateTime.now();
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

    public String getPayloadJson() {
        return payloadJson;
    }

    public void setPayloadJson(String payloadJson) {
        this.payloadJson = payloadJson;
    }

    public LocalDateTime getFetchedAt() {
        return fetchedAt;
    }

    public void setFetchedAt(LocalDateTime fetchedAt) {
        this.fetchedAt = fetchedAt;
    }

    public String getChecksumSha256() {
        return checksumSha256;
    }

    public void setChecksumSha256(String checksumSha256) {
        this.checksumSha256 = checksumSha256;
    }
}
