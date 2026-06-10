package com.ucp.api.service;

import com.ucp.api.dto.*;
import com.ucp.api.entity.*;
import com.ucp.api.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class IngestionService {
    private static final Logger logger = LoggerFactory.getLogger(IngestionService.class);

    private final IngestionRunRepository ingestionRunRepository;
    private final CarListingRawRepository carListingRawRepository;
    private final CarListingCuratedRepository carListingCuratedRepository;
    private final CarListingRejectedRepository carListingRejectedRepository;
    private final BrandRepository brandRepository;
    private final ModelRepository modelRepository;
    private final VariantRepository variantRepository;
    private final SourceBrandMapRepository sourceBrandMapRepository;

    public IngestionService(IngestionRunRepository ingestionRunRepository,
                           CarListingRawRepository carListingRawRepository,
                           CarListingCuratedRepository carListingCuratedRepository,
                           CarListingRejectedRepository carListingRejectedRepository,
                           BrandRepository brandRepository,
                           ModelRepository modelRepository,
                           VariantRepository variantRepository,
                           SourceBrandMapRepository sourceBrandMapRepository) {
        this.ingestionRunRepository = ingestionRunRepository;
        this.carListingRawRepository = carListingRawRepository;
        this.carListingCuratedRepository = carListingCuratedRepository;
        this.carListingRejectedRepository = carListingRejectedRepository;
        this.brandRepository = brandRepository;
        this.modelRepository = modelRepository;
        this.variantRepository = variantRepository;
        this.sourceBrandMapRepository = sourceBrandMapRepository;
    }

    /**
     * Process an ingestion request from an external source
     */
    public IngestionResponse processIngestion(IngestionRequest request) {
        logger.info("Starting ingestion for source: {}", request.getSourceName());

        IngestionRun ingestionRun = new IngestionRun(request.getSourceName());
        ingestionRun = ingestionRunRepository.save(ingestionRun);
        logger.info("Created ingestion run: {}", ingestionRun.getId());

        int totalReceived = (request.getListings() != null ? request.getListings().size() : 0) +
                           (request.getFailedListings() != null ? request.getFailedListings().size() : 0);
        
        // Process raw listings
        if (request.getListings() != null && !request.getListings().isEmpty()) {
            for (CarListingDto listing : request.getListings()) {
                processListing(ingestionRun, listing);
            }
        }

        // Store failed listings
        if (request.getFailedListings() != null && !request.getFailedListings().isEmpty()) {
            for (FailedListingDto failed : request.getFailedListings()) {
                String failedJson = failed.getRawData() != null ? 
                    failed.getRawData().toString() : "{}";
                CarListingRejected rejected = new CarListingRejected(
                    ingestionRun,
                    request.getSourceName(),
                    failed.getReason(),
                    failedJson
                );
                carListingRejectedRepository.save(rejected);
                ingestionRun.setRejectedCount(ingestionRun.getRejectedCount() + 1);
            }
        }

        // Update ingestion run with final stats
        ingestionRun.setEndedAt(LocalDateTime.now());
        ingestionRun.setStatus("COMPLETED");
        ingestionRun.setRawCount((int) carListingRawRepository.countByIngestionRun(ingestionRun));
        ingestionRun.setCuratedCount((int) carListingCuratedRepository.countByIngestionRun(ingestionRun));
        ingestionRun = ingestionRunRepository.save(ingestionRun);

        logger.info("Completed ingestion run {}: raw={}, curated={}, rejected={}", 
            ingestionRun.getId(),
            ingestionRun.getRawCount(),
            ingestionRun.getCuratedCount(),
            ingestionRun.getRejectedCount()
        );

        return new IngestionResponse(
            true,
            "Ingestion completed successfully",
            ingestionRun.getId(),
            ingestionRun.getRawCount(),
            ingestionRun.getCuratedCount(),
            ingestionRun.getRejectedCount()
        );
    }

    /**
     * Process a single listing
     */
    private void processListing(IngestionRun ingestionRun, CarListingDto listing) {
        try {
            if (carListingRawRepository.existsBySourceNameAndChecksumSha256(
                listing.getSourceName(), listing.getChecksum())) {
                return;
            }

            // Store raw listing
            CarListingRaw rawListing = new CarListingRaw(
                ingestionRun,
                listing.getSourceName(),
                listing.getRawData(),
                listing.getChecksum()
            );
            carListingRawRepository.save(rawListing);

            // Find or create brand mapping
            Brand brand = null;
            Optional<Brand> existingBrand = brandRepository.findByCanonicalNameIgnoreCase(listing.getBrand());
            if (existingBrand.isPresent()) {
                brand = existingBrand.get();
            } else {
                logger.warn("Brand not found: {}", listing.getBrand());
                ingestionRun.setUnmappedCount(ingestionRun.getUnmappedCount() + 1);
                return;
            }

            // Update brand mapping
            updateOrCreateBrandMap(listing.getSourceName(), listing.getBrand(), brand);

            // Find or create model mapping
            Optional<Model> existingModel = modelRepository.findByBrandAndCanonicalNameIgnoreCase(
                brand, listing.getModel()
            );
            if (existingModel.isEmpty()) {
                logger.warn("Model not found: {} for brand {}", listing.getModel(), listing.getBrand());
                ingestionRun.setUnmappedCount(ingestionRun.getUnmappedCount() + 1);
                return;
            }
            Model model = existingModel.get();

            // Create curated listing
            CarListingCurated curatedListing = new CarListingCurated(
                ingestionRun,
                listing.getSourceName(),
                brand,
                model
            );
            curatedListing.setSourceListingId(listing.getSourceName());
            curatedListing.setManufactureYear(listing.getManufactureYear());
            curatedListing.setKilometersDriven(listing.getKilometersDriven());
            curatedListing.setFuelType(listing.getFuelType());
            curatedListing.setTransmission(listing.getTransmission());
            curatedListing.setOwners(listing.getOwners());
            curatedListing.setCity(listing.getCity());
            curatedListing.setListedPrice(new BigDecimal(listing.getListedPrice()));

            carListingCuratedRepository.save(curatedListing);
            logger.debug("Curated listing saved: {} {} (ID: {})", 
                listing.getBrand(), listing.getModel(), curatedListing.getId());

        } catch (Exception e) {
            logger.error("Error processing listing: {}", e.getMessage(), e);
            ingestionRun.setRejectedCount(ingestionRun.getRejectedCount() + 1);
        }
    }

    /**
     * Update or create source brand mapping
     */
    private void updateOrCreateBrandMap(String sourceName, String sourceBrand, Brand brand) {
        Optional<SourceBrandMap> existing = sourceBrandMapRepository.findBySourceNameAndSourceBrand(
            sourceName, sourceBrand
        );
        
        if (existing.isPresent()) {
            SourceBrandMap map = existing.get();
            map.setLastSeenAt(LocalDateTime.now());
            sourceBrandMapRepository.save(map);
        } else {
            SourceBrandMap newMap = new SourceBrandMap(sourceName, sourceBrand, brand);
            sourceBrandMapRepository.save(newMap);
        }
    }

    /**
     * Get ingestion run details
     */
    public IngestionResponse getIngestionStatus(Long ingestionRunId) {
        Optional<IngestionRun> run = ingestionRunRepository.findById(ingestionRunId);
        if (run.isEmpty()) {
            return new IngestionResponse(false, "Ingestion run not found", null, 0, 0, 0);
        }

        IngestionRun ingestionRun = run.get();
        return new IngestionResponse(
            true,
            "Ingestion status retrieved",
            ingestionRun.getId(),
            ingestionRun.getRawCount(),
            ingestionRun.getCuratedCount(),
            ingestionRun.getRejectedCount()
        );
    }

    /**
     * Get recent ingestion runs for a source
     */
    public List<IngestionRun> getRecentIngestions(String sourceName, int limit) {
        List<IngestionRun> runs = ingestionRunRepository.findBySourceNameOrderByStartedAtDesc(sourceName);
        return runs.stream().limit(limit).collect(Collectors.toList());
    }
}
