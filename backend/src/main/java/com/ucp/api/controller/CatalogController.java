package com.ucp.api.controller;

import com.ucp.api.entity.Brand;
import com.ucp.api.entity.Model;
import com.ucp.api.repository.BrandRepository;
import com.ucp.api.repository.ModelRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {
    private final BrandRepository brandRepository;
    private final ModelRepository modelRepository;

    public CatalogController(BrandRepository brandRepository, ModelRepository modelRepository) {
        this.brandRepository = brandRepository;
        this.modelRepository = modelRepository;
    }

    @GetMapping("/brands")
    public List<String> getBrands(@RequestParam(defaultValue = "") String query) {
        String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);
        return brandRepository.findByActiveTrue().stream()
                .map(Brand::getCanonicalName)
                .filter(name -> normalizedQuery.isEmpty() || name.toLowerCase(Locale.ROOT).startsWith(normalizedQuery))
                .sorted(String::compareToIgnoreCase)
                .collect(Collectors.toList());
    }

    @GetMapping("/models")
    public List<String> getModels(
            @RequestParam String brand,
            @RequestParam(defaultValue = "") String query
    ) {
        String normalizedBrand = brand.trim();
        String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);

        Brand matchedBrand = brandRepository.findByCanonicalNameIgnoreCase(normalizedBrand).orElse(null);
        if (matchedBrand == null) {
            return List.of();
        }

        return modelRepository.findByBrandAndActiveTrue(matchedBrand).stream()
                .map(Model::getCanonicalName)
                .filter(name -> normalizedQuery.isEmpty() || name.toLowerCase(Locale.ROOT).startsWith(normalizedQuery) || name.toLowerCase(Locale.ROOT).contains(normalizedQuery))
                .sorted(String::compareToIgnoreCase)
                .collect(Collectors.toList());
    }
}
