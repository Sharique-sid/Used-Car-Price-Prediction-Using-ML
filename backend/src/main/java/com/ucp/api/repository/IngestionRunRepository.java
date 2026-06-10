package com.ucp.api.repository;

import com.ucp.api.entity.IngestionRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IngestionRunRepository extends JpaRepository<IngestionRun, Long> {
    List<IngestionRun> findBySourceNameOrderByStartedAtDesc(String sourceName);
}
