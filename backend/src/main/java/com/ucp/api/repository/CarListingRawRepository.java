package com.ucp.api.repository;

import com.ucp.api.entity.CarListingRaw;
import com.ucp.api.entity.IngestionRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarListingRawRepository extends JpaRepository<CarListingRaw, Long> {
    long countByIngestionRun(IngestionRun ingestionRun);
    boolean existsBySourceNameAndChecksumSha256(String sourceName, String checksumSha256);
}
