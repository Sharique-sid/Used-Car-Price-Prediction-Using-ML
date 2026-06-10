package com.ucp.api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a dataset source (Kaggle, CarDekho API, etc.)
 */
@Entity
@Table(name = "dataset_sources")
public class DatasetSource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String sourceName;

    @Column(nullable = false, length = 40)
    private String sourceType; // KAGGLE, API, SCRAPER

    @Column(length = 120)
    private String licenseName;

    @Column(length = 60)
    private String fetchMethod;

    @Column(length = 80)
    private String scheduleCron;

    @Column(nullable = false)
    private Boolean activeFlag = true;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    public DatasetSource() {}

    public DatasetSource(String sourceName, String sourceType) {
        this.sourceName = sourceName;
        this.sourceType = sourceType;
        this.createdAt = LocalDateTime.now();
        this.activeFlag = true;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getLicenseName() {
        return licenseName;
    }

    public void setLicenseName(String licenseName) {
        this.licenseName = licenseName;
    }

    public String getFetchMethod() {
        return fetchMethod;
    }

    public void setFetchMethod(String fetchMethod) {
        this.fetchMethod = fetchMethod;
    }

    public String getScheduleCron() {
        return scheduleCron;
    }

    public void setScheduleCron(String scheduleCron) {
        this.scheduleCron = scheduleCron;
    }

    public Boolean getActiveFlag() {
        return activeFlag;
    }

    public void setActiveFlag(Boolean activeFlag) {
        this.activeFlag = activeFlag;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
