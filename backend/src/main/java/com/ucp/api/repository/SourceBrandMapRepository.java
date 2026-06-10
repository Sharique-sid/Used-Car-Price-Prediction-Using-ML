package com.ucp.api.repository;

import com.ucp.api.entity.SourceBrandMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SourceBrandMapRepository extends JpaRepository<SourceBrandMap, Long> {
    Optional<SourceBrandMap> findBySourceNameAndSourceBrand(String sourceName, String sourceBrand);
}
