package com.ucp.api.repository;

import com.ucp.api.entity.Brand;
import com.ucp.api.entity.CarListingCurated;
import com.ucp.api.entity.IngestionRun;
import com.ucp.api.entity.Model;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarListingCuratedRepository extends JpaRepository<CarListingCurated, Long> {
    long countByIngestionRun(IngestionRun ingestionRun);
    long countByBrandAndModel(Brand brand, Model model);
}
