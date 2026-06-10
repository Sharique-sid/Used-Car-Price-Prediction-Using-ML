package com.ucp.api.entity;

import jakarta.persistence.*;

/**
 * Represents a car model variant in the canonical catalog
 */
@Entity
@Table(name = "variants")
public class Variant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private Model model;

    @Column(nullable = false, length = 180)
    private String canonicalName;

    @Column(length = 40)
    private String fuelTypeDefault;

    @Column(length = 40)
    private String transmissionDefault;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false)
    private java.time.LocalDateTime createdAt;

    public Variant() {}

    public Variant(Model model, String canonicalName) {
        this.model = model;
        this.canonicalName = canonicalName;
        this.active = true;
        this.createdAt = java.time.LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Model getModel() {
        return model;
    }

    public void setModel(Model model) {
        this.model = model;
    }

    public String getCanonicalName() {
        return canonicalName;
    }

    public void setCanonicalName(String canonicalName) {
        this.canonicalName = canonicalName;
    }

    public String getFuelTypeDefault() {
        return fuelTypeDefault;
    }

    public void setFuelTypeDefault(String fuelTypeDefault) {
        this.fuelTypeDefault = fuelTypeDefault;
    }

    public String getTransmissionDefault() {
        return transmissionDefault;
    }

    public void setTransmissionDefault(String transmissionDefault) {
        this.transmissionDefault = transmissionDefault;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
