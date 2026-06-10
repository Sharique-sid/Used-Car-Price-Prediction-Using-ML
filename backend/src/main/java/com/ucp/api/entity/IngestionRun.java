package com.ucp.api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents an ingestion run (batch processing of data from a source)
 */
@Entity
@Table(name = "ingestion_runs")
public class IngestionRun {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String sourceName;

    @Column(nullable = false)
    private LocalDateTime startedAt;

    @Column
    private LocalDateTime endedAt;

    @Column(nullable = false, length = 30)
    private String status; // IN_PROGRESS, COMPLETED, FAILED

    @Column(nullable = false)
    private Integer rawCount = 0;

    @Column(nullable = false)
    private Integer curatedCount = 0;

    @Column(nullable = false)
    private Integer rejectedCount = 0;

    @Column(nullable = false)
    private Integer unmappedCount = 0;

    @Column(length = 500)
    private String notes;

    public IngestionRun() {}

    public IngestionRun(String sourceName) {
        this.sourceName = sourceName;
        this.startedAt = LocalDateTime.now();
        this.status = "IN_PROGRESS";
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

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public Integer getUnmappedCount() {
        return unmappedCount;
    }

    public void setUnmappedCount(Integer unmappedCount) {
        this.unmappedCount = unmappedCount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
