-- Ingestion and knowledge schema for used-car catalog and training pipeline.
-- Compatible with MySQL and H2 (MySQL mode).

CREATE TABLE IF NOT EXISTS dataset_sources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(100) NOT NULL,
    source_type VARCHAR(40) NOT NULL,
    license_name VARCHAR(120),
    fetch_method VARCHAR(60),
    schedule_cron VARCHAR(80),
    active_flag BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL,
    UNIQUE KEY uk_dataset_sources_name (source_name)
);

CREATE TABLE IF NOT EXISTS brands (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    canonical_name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_brands_name (canonical_name)
);

CREATE TABLE IF NOT EXISTS models (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand_id BIGINT NOT NULL,
    canonical_name VARCHAR(120) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_models_brand FOREIGN KEY (brand_id) REFERENCES brands(id),
    UNIQUE KEY uk_models_brand_name (brand_id, canonical_name)
);

CREATE TABLE IF NOT EXISTS variants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    model_id BIGINT NOT NULL,
    canonical_name VARCHAR(180) NOT NULL,
    fuel_type_default VARCHAR(40),
    transmission_default VARCHAR(40),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_variants_model FOREIGN KEY (model_id) REFERENCES models(id),
    UNIQUE KEY uk_variants_model_name (model_id, canonical_name)
);

CREATE TABLE IF NOT EXISTS ingestion_runs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(100) NOT NULL,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ended_at TIMESTAMP NULL,
    status VARCHAR(30) NOT NULL,
    raw_count INT NOT NULL DEFAULT 0,
    curated_count INT NOT NULL DEFAULT 0,
    rejected_count INT NOT NULL DEFAULT 0,
    unmapped_count INT NOT NULL DEFAULT 0,
    notes VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS source_brand_map (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(100) NOT NULL,
    source_brand VARCHAR(160) NOT NULL,
    brand_id BIGINT NOT NULL,
    confidence DECIMAL(5,4) NOT NULL DEFAULT 1.0000,
    last_seen_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_source_brand_map_brand FOREIGN KEY (brand_id) REFERENCES brands(id),
    UNIQUE KEY uk_source_brand_map (source_name, source_brand)
);

CREATE TABLE IF NOT EXISTS source_model_map (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(100) NOT NULL,
    source_model VARCHAR(180) NOT NULL,
    model_id BIGINT NOT NULL,
    confidence DECIMAL(5,4) NOT NULL DEFAULT 1.0000,
    last_seen_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_source_model_map_model FOREIGN KEY (model_id) REFERENCES models(id),
    UNIQUE KEY uk_source_model_map (source_name, source_model)
);

CREATE TABLE IF NOT EXISTS source_variant_map (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(100) NOT NULL,
    source_variant VARCHAR(220) NOT NULL,
    variant_id BIGINT NOT NULL,
    confidence DECIMAL(5,4) NOT NULL DEFAULT 1.0000,
    last_seen_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_source_variant_map_variant FOREIGN KEY (variant_id) REFERENCES variants(id),
    UNIQUE KEY uk_source_variant_map (source_name, source_variant)
);

CREATE TABLE IF NOT EXISTS car_listings_raw (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ingestion_run_id BIGINT NOT NULL,
    source_name VARCHAR(100) NOT NULL,
    source_listing_id VARCHAR(120),
    payload_json TEXT NOT NULL,
    fetched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    checksum_sha256 CHAR(64) NOT NULL,
    CONSTRAINT fk_car_listings_raw_ingestion_run FOREIGN KEY (ingestion_run_id) REFERENCES ingestion_runs(id),
    UNIQUE KEY uk_car_listings_raw_checksum (source_name, checksum_sha256)
);

CREATE TABLE IF NOT EXISTS car_listings_curated (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ingestion_run_id BIGINT NOT NULL,
    source_name VARCHAR(100) NOT NULL,
    source_listing_id VARCHAR(120),
    brand_id BIGINT NOT NULL,
    model_id BIGINT NOT NULL,
    variant_id BIGINT,
    manufacture_year INT NOT NULL,
    kilometers_driven INT NOT NULL,
    fuel_type VARCHAR(40) NOT NULL,
    transmission VARCHAR(40) NOT NULL,
    owners INT NOT NULL,
    city VARCHAR(100),
    listed_price DECIMAL(12,2) NOT NULL,
    listing_date DATE,
    fingerprint_sha256 CHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_car_listings_curated_ingestion_run FOREIGN KEY (ingestion_run_id) REFERENCES ingestion_runs(id),
    CONSTRAINT fk_car_listings_curated_brand FOREIGN KEY (brand_id) REFERENCES brands(id),
    CONSTRAINT fk_car_listings_curated_model FOREIGN KEY (model_id) REFERENCES models(id),
    CONSTRAINT fk_car_listings_curated_variant FOREIGN KEY (variant_id) REFERENCES variants(id),
    UNIQUE KEY uk_car_listings_curated_fingerprint (source_name, fingerprint_sha256)
);

CREATE TABLE IF NOT EXISTS car_listings_rejected (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ingestion_run_id BIGINT NOT NULL,
    source_name VARCHAR(100) NOT NULL,
    source_listing_id VARCHAR(120),
    reject_reason VARCHAR(160) NOT NULL,
    payload_json TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_car_listings_rejected_ingestion_run FOREIGN KEY (ingestion_run_id) REFERENCES ingestion_runs(id)
);

CREATE TABLE IF NOT EXISTS training_runs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dataset_version VARCHAR(80) NOT NULL,
    model_version VARCHAR(80) NOT NULL,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ended_at TIMESTAMP NULL,
    sample_count INT NOT NULL,
    feature_columns VARCHAR(1200) NOT NULL,
    metrics_json TEXT NOT NULL,
    model_artifact_path VARCHAR(300) NOT NULL,
    status VARCHAR(30) NOT NULL,
    notes VARCHAR(500),
    UNIQUE KEY uk_training_runs_model_version (model_version)
);

CREATE INDEX idx_models_brand_id ON models(brand_id);
CREATE INDEX idx_variants_model_id ON variants(model_id);
CREATE INDEX idx_ingestion_runs_source_started ON ingestion_runs(source_name, started_at);
CREATE INDEX idx_source_brand_map_brand_id ON source_brand_map(brand_id);
CREATE INDEX idx_source_model_map_model_id ON source_model_map(model_id);
CREATE INDEX idx_source_variant_map_variant_id ON source_variant_map(variant_id);
CREATE INDEX idx_car_listings_raw_ingestion_run_id ON car_listings_raw(ingestion_run_id);
CREATE INDEX idx_car_listings_curated_ingestion_run_id ON car_listings_curated(ingestion_run_id);
CREATE INDEX idx_car_listings_curated_brand_model ON car_listings_curated(brand_id, model_id);
CREATE INDEX idx_car_listings_curated_year_city ON car_listings_curated(manufacture_year, city);
CREATE INDEX idx_car_listings_curated_price ON car_listings_curated(listed_price);
CREATE INDEX idx_car_listings_rejected_ingestion_run_id ON car_listings_rejected(ingestion_run_id);
