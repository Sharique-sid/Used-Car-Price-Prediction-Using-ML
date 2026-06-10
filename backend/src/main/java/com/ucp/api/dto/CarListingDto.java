package com.ucp.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for individual car listing
 */
public class CarListingDto {
    @JsonProperty("source_name")
    private String sourceName;

    @JsonProperty("brand")
    private String brand;

    @JsonProperty("model")
    private String model;

    @JsonProperty("manufacture_year")
    private Integer manufactureYear;

    @JsonProperty("kilometers_driven")
    private Integer kilometersDriven;

    @JsonProperty("fuel_type")
    private String fuelType;

    @JsonProperty("transmission")
    private String transmission;

    @JsonProperty("owners")
    private Integer owners;

    @JsonProperty("city")
    private String city;

    @JsonProperty("listed_price")
    private Double listedPrice;

    @JsonProperty("raw_data")
    private String rawData;

    @JsonProperty("checksum")
    private String checksum;

    // Getters and Setters
    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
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

    public Double getListedPrice() {
        return listedPrice;
    }

    public void setListedPrice(Double listedPrice) {
        this.listedPrice = listedPrice;
    }

    public String getRawData() {
        return rawData;
    }

    public void setRawData(String rawData) {
        this.rawData = rawData;
    }

    public String getChecksum() {
        return checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }
}
