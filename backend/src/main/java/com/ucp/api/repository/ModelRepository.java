package com.ucp.api.repository;

import com.ucp.api.entity.Brand;
import com.ucp.api.entity.Model;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ModelRepository extends JpaRepository<Model, Long> {
    Optional<Model> findByBrandAndCanonicalNameIgnoreCase(Brand brand, String canonicalName);
    List<Model> findByBrandAndActiveTrue(Brand brand);
}
