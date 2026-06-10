package com.ucp.api.repository;

import com.ucp.api.entity.CarListingRejected;
import com.ucp.api.entity.IngestionRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarListingRejectedRepository extends JpaRepository<CarListingRejected, Long> {
    long countByIngestionRun(IngestionRun ingestionRun);
}
