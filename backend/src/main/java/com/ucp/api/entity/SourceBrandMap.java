package com.ucp.api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a brand mapping from a source to canonical catalog
 */
@Entity
@Table(name = "source_brand_map")
public class SourceBrandMap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String sourceName;

    @Column(nullable = false, length = 160)
    private String sourceBrand;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Column(nullable = false, precision = 5, scale = 4)
    private java.math.BigDecimal confidence = new java.math.BigDecimal("1.0000");

    @Column(nullable = false)
    private LocalDateTime lastSeenAt;

    public SourceBrandMap() {}

    public SourceBrandMap(String sourceName, String sourceBrand, Brand brand) {
        this.sourceName = sourceName;
        this.sourceBrand = sourceBrand;
        this.brand = brand;
        this.confidence = new java.math.BigDecimal("1.0000");
        this.lastSeenAt = LocalDateTime.now();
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

    public String getSourceBrand() {
        return sourceBrand;
    }

    public void setSourceBrand(String sourceBrand) {
        this.sourceBrand = sourceBrand;
    }

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public java.math.BigDecimal getConfidence() {
        return confidence;
    }

    public void setConfidence(java.math.BigDecimal confidence) {
        this.confidence = confidence;
    }

    public LocalDateTime getLastSeenAt() {
        return lastSeenAt;
    }

    public void setLastSeenAt(LocalDateTime lastSeenAt) {
        this.lastSeenAt = lastSeenAt;
    }
}
