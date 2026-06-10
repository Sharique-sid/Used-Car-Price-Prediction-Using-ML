package com.ucp.api.controller;

import com.ucp.api.dto.IngestionRequest;
import com.ucp.api.dto.IngestionResponse;
import com.ucp.api.entity.IngestionRun;
import com.ucp.api.service.IngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ingestion")
@CrossOrigin(origins = "*", maxAge = 3600)
public class IngestionController {
    private static final Logger logger = LoggerFactory.getLogger(IngestionController.class);

    private final IngestionService ingestionService;

    public IngestionController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    /**
     * Process ingestion from Kaggle or other sources
     */
    @PostMapping("/kaggle")
    public ResponseEntity<IngestionResponse> ingestKaggleData(@RequestBody IngestionRequest request) {
        logger.info("Received ingestion request from: {}", request.getSourceName());
        
        try {
            IngestionResponse response = ingestionService.processIngestion(request);
            if (response.isSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            logger.error("Error processing ingestion: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new IngestionResponse(false, "Error: " + e.getMessage(), null, 0, 0, 0));
        }
    }

    /**
     * Get status of an ingestion run
     */
    @GetMapping("/status/{ingestionRunId}")
    public ResponseEntity<IngestionResponse> getIngestionStatus(@PathVariable Long ingestionRunId) {
        logger.info("Fetching status for ingestion run: {}", ingestionRunId);
        
        IngestionResponse response = ingestionService.getIngestionStatus(ingestionRunId);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    /**
     * Get recent ingestion runs for a source
     */
    @GetMapping("/recent/{sourceName}")
    public ResponseEntity<?> getRecentIngestions(
            @PathVariable String sourceName,
            @RequestParam(defaultValue = "10") int limit) {
        logger.info("Fetching recent {} ingestions for source: {}", limit, sourceName);
        
        try {
            List<IngestionRun> runs = ingestionService.getRecentIngestions(sourceName, limit);
            return ResponseEntity.ok(runs);
        } catch (Exception e) {
            logger.error("Error fetching ingestions: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Health check for ingestion service
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok("{\"status\":\"ok\",\"service\":\"ingestion\"}");
    }
}
