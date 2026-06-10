package com.ucp.api.repository;

import com.ucp.api.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {
    Optional<Brand> findByCanonicalNameIgnoreCase(String canonicalName);
    List<Brand> findByActiveTrue();
}
