package com.ucp.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a curated/normalized car listing ready for ML
 */
@Entity
@Table(name = "car_listings_curated")
public class CarListingCurated {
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private Model model;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    private Variant variant;

    @Column(nullable = false)
    private Integer manufactureYear;

    @Column(nullable = false)
    private Integer kilometersDriven;

    @Column(nullable = false, length = 40)
    private String fuelType;

    @Column(nullable = false, length = 40)
    private String transmission;

    @Column(nullable = false)
    private Integer owners;

    @Column(length = 100)
    private String city;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal listedPrice;

    @Column
    private LocalDate listingDate;

    @Column(length = 64)
    private String fingerprintSha256;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public CarListingCurated() {}

    public CarListingCurated(IngestionRun ingestionRun, String sourceName, Brand brand, Model model) {
        this.ingestionRun = ingestionRun;
        this.sourceName = sourceName;
        this.brand = brand;
        this.model = model;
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

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public Model getModel() {
        return model;
    }

    public void setModel(Model model) {
        this.model = model;
    }

    public Variant getVariant() {
        return variant;
    }

    public void setVariant(Variant variant) {
        this.variant = variant;
    }

    public Integer getManufactureYear() {
        return manufactureYear;
    }

    public void setManufactureYear(Integer manufactureYear) {
        this.manufactureYear = manufactureYear;
    }

    public Integer getKilometersDriven() {
        return kilometersDriven;
    }

    public void setKilometersDriven(Integer kilometersDriven) {
        this.kilometersDriven = kilometersDriven;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public String getTransmission() {
        return transmission;
    }

    public void setTransmission(String transmission) {
        this.transmission = transmission;
    }

    public Integer getOwners() {
        return owners;
    }

    public void setOwners(Integer owners) {
        this.owners = owners;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public BigDecimal getListedPrice() {
        return listedPrice;
    }

    public void setListedPrice(BigDecimal listedPrice) {
        this.listedPrice = listedPrice;
    }

    public LocalDate getListingDate() {
        return listingDate;
    }

    public void setListingDate(LocalDate listingDate) {
        this.listingDate = listingDate;
    }

    public String getFingerprintSha256() {
        return fingerprintSha256;
    }

    public void setFingerprintSha256(String fingerprintSha256) {
        this.fingerprintSha256 = fingerprintSha256;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
