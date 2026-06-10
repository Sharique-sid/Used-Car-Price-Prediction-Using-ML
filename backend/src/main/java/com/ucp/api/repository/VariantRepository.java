package com.ucp.api.repository;

import com.ucp.api.entity.Model;
import com.ucp.api.entity.Variant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VariantRepository extends JpaRepository<Variant, Long> {
    Optional<Variant> findByModelAndCanonicalNameIgnoreCase(Model model, String canonicalName);
    List<Variant> findByModelAndActiveTrue(Model model);
}
