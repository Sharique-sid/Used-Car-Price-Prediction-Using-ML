package com.ucp.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ucp.api.entity.PredictionLog;

public interface PredictionLogRepository extends JpaRepository<PredictionLog, Long> {
}
