# Data Ingestion Integration (Local-First + Optional Kaggle)

This module provides **local-first CSV ingestion** for the Used Car Price Prediction system, with optional Kaggle download support when needed.

## Architecture Overview

### Components

1. **Python Ingestion Modules** (`local_ingestion.py`, `kaggle_ingestion.py`)
  - Local CSV ingestion as default
  - Optional Kaggle API download path
   - Data normalization with brand/model mapping
   - JSON payload generation
   - HTTP integration with backend

2. **Java Backend Services**
   - **IngestionService**: Orchestrates the ingestion pipeline
   - **IngestionController**: REST API endpoints for ingestion operations
   - **Repositories**: Data access layer for ingestion entities

3. **Database Schema** (Flyway Migrations)
   - **V1__ingestion_schema.sql**: 13-table schema for ingestion infrastructure
   - **V2__seed_catalog.sql**: Seed data with 12 brands and 25+ models

### Data Flow

```
Local CSV (or Kaggle API) → Python Ingestion Module → Data Normalization 
   → HTTP POST to /api/ingestion/kaggle 
   → Java Ingestion Service → Database Storage
   → Canonical Catalog (brands, models, variants)
   → Car Listings (raw, curated, rejected)
   → ML Training Pipeline
```

## Setup

### Python Dependencies

```bash
pip install kaggle pandas requests
```

### Optional Kaggle Authentication

1. Create a Kaggle account at https://www.kaggle.com
2. Go to Account Settings → API → "Create New API Token"
3. Place the `kaggle.json` file in `~/.kaggle/` (Linux/Mac) or `%USERPROFILE%\.kaggle\` (Windows)
4. Set permissions: `chmod 600 ~/.kaggle/kaggle.json` (Linux/Mac)

## Usage

### Python: Ingest Local CSV (Default)

```python
from local_ingestion import LocalCarDataIngestion
from pathlib import Path

ingestion = LocalCarDataIngestion(backend_url='http://localhost:8082')
csv_file = Path(r'd:\UCP\cars_data_clean.csv')

normalized, failed = ingestion.load_and_normalize_csv(csv_file, source_name='LocalCSV')
success = ingestion.send_ingestion_request(normalized, failed, batch_size=500)
print(f"Ingestion success: {success}")
```

### Python: Download and Ingest Kaggle Data (Optional)

```python
from kaggle_ingestion import CarDataIngestion

# Initialize ingestion client
ingestion = CarDataIngestion(backend_url='http://localhost:8082')

# Download dataset
data_dir = ingestion.download_kaggle_dataset('nehalbirpatel/used-car-price-prediction')

# Find and process CSV files
csv_files = ingestion.find_csv_files(data_dir)
for csv_file in csv_files:
    normalized, failed = ingestion.load_and_normalize_csv(csv_file)
    success = ingestion.send_ingestion_request(normalized, failed)
    print(f"Ingestion success: {success}")
```

### Command Line (Local Default)

```bash
cd inference-service
python local_ingestion.py
```

### Command Line (Optional Kaggle Download)

```bash
cd inference-service
set USE_KAGGLE_DOWNLOAD=true
python local_ingestion.py
```

## REST API Endpoints

### 1. Ingest Kaggle Data

**POST** `/api/ingestion/kaggle`

```bash
curl -X POST http://localhost:8082/api/ingestion/kaggle \
  -H "Content-Type: application/json" \
  -d '{
    "source_name": "Kaggle",
    "listings": [
      {
        "source_name": "Kaggle",
        "brand": "Maruti",
        "model": "Swift",
        "manufacture_year": 2020,
        "kilometers_driven": 15000,
        "fuel_type": "Petrol",
        "transmission": "Manual",
        "owners": 1,
        "city": "Delhi",
        "listed_price": 650000,
        "raw_data": "{}",
        "checksum": "abc123"
      }
    ],
    "failed_listings": [],
    "ingestion_timestamp": "2026-04-23T10:00:00"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Ingestion completed successfully",
  "ingestion_run_id": 1,
  "raw_count": 1,
  "curated_count": 1,
  "rejected_count": 0
}
```

### 2. Get Ingestion Status

**GET** `/api/ingestion/status/{ingestionRunId}`

```bash
curl http://localhost:8082/api/ingestion/status/1
```

**Response:**
```json
{
  "success": true,
  "message": "Ingestion status retrieved",
  "ingestion_run_id": 1,
  "raw_count": 1500,
  "curated_count": 1450,
  "rejected_count": 50
}
```

### 3. Get Recent Ingestions

**GET** `/api/ingestion/recent/{sourceName}?limit=10`

```bash
curl "http://localhost:8082/api/ingestion/recent/Kaggle?limit=5"
```

**Response:**
```json
[
  {
    "id": 3,
    "sourceName": "Kaggle",
    "startedAt": "2026-04-23T11:00:00",
    "endedAt": "2026-04-23T11:05:00",
    "status": "COMPLETED",
    "rawCount": 2000,
    "curatedCount": 1950,
    "rejectedCount": 50
  }
]
```

### 4. Health Check

**GET** `/api/ingestion/health`

```bash
curl http://localhost:8082/api/ingestion/health
```

**Response:**
```json
{
  "status": "ok",
  "service": "ingestion"
}
```

## Data Normalization

### Brand Normalization

The system maps source brand names to canonical forms:

```
maruti suzuki → Maruti
hyundai → Hyundai
bmw → BMW
```

See `BRAND_NORMALIZATION` dict in `kaggle_ingestion.py` for complete mappings.

### Model Normalization

Models are normalized per brand:

```
Maruti: {
  'swift': 'Swift',
  'baleno': 'Baleno',
  'wagon r': 'Wagon R'
}
```

### Fuel Type Normalization

```
petrol → Petrol
diesel → Diesel
cng → CNG
electric → Electric
```

### Transmission Normalization

```
manual → Manual
automatic → Automatic
auto → Automatic
cvt → Automatic
```

## Database Schema

### Key Tables

**ingestion_runs**
- Tracks each batch ingestion with status and counts
- Records raw, curated, rejected, and unmapped listings

**car_listings_raw**
- Stores complete JSON payload from source
- De-duplication via SHA256 checksum

**car_listings_curated**
- Normalized structured data
- Linked to canonical brands, models, variants
- Ready for ML training

**car_listings_rejected**
- Failed ingestions with rejection reason
- For debugging and quality monitoring

**source_brand_map**, **source_model_map**
- Maps source variations to canonical catalog
- Tracks confidence and last seen timestamp
- Enables fuzzy matching and learning

## Supported Datasets

### Kaggle Datasets

1. **Used Car Price Prediction** (Primary)
   - URL: https://www.kaggle.com/datasets/nehalbirpatel/used-car-price-prediction
   - Format: CSV with columns: brand, model, year, km_driven, fuel_type, transmission, owners, city, price

2. **Used Cars Price Prediction** (Alternative)
   - URL: https://www.kaggle.com/datasets/avikaslipal/used-cars-price-prediction-dataset
   - Similar structure with different field names

## Performance & Scalability

- **Batch Processing**: Handles 1000+ listings per request
- **De-duplication**: SHA256 checksums prevent duplicate ingestion
- **Confidence Scoring**: Brand/model mappings track accuracy
- **Async Ready**: Can be extended with Spring async/batch processing

## Error Handling

The system gracefully handles:

- **Invalid brand/model**: Stored in `car_listings_rejected`
- **Missing fields**: Validated and rejected with reason
- **Duplicate listings**: Detected via checksum, skipped
- **Mapping failures**: Records unmapped count in ingestion run
- **Network errors**: Python module with retry logic

## Monitoring & Analytics

### Ingestion Metrics

```sql
-- Total listings by source
SELECT source_name, COUNT(*) as count 
FROM car_listings_curated 
GROUP BY source_name;

-- Rejection rate by source
SELECT source_name, 
       rejected_count, 
       (rejected_count / (raw_count + rejected_count)) * 100 as rejection_rate
FROM ingestion_runs;

-- Mapping effectiveness
SELECT brand, model, COUNT(*) as listings
FROM car_listings_curated
GROUP BY brand, model
ORDER BY listings DESC;
```

## Next Steps

1. **Implement Web Scraping**: Add CarDekho and other site connectors
2. **Scheduled Ingestion**: Use Spring Scheduling for periodic Kaggle updates
3. **Real-time Updates**: Webhook-based ingestion from APIs
4. **ML Retraining**: Auto-trigger model retraining when new data exceeds thresholds
5. **Quality Scoring**: ML-based outlier detection for ingested data

## Troubleshooting

### Kaggle API Authentication Fails
- Verify `kaggle.json` exists in correct directory
- Check file permissions: `chmod 600 ~/.kaggle/kaggle.json`
- Regenerate API token on Kaggle website

### Port 8082 Already in Use
```bash
# Kill process using port 8082
lsof -ti:8082 | xargs kill -9
```

### Backend Ingestion Fails
- Check backend logs: `/var/log/backend.log`
- Verify MySQL/H2 database is running
- Confirm Flyway migrations have run
- Check `/api/ingestion/health` endpoint

### Data Not Appearing in Database
- Verify CSV column names match normalization rules
- Check `car_listings_rejected` for rejection reasons
- Monitor ingestion run status directly in database

## Contributing

To add support for new datasources:

1. Extend `KaggleCarDataIngestion` class
2. Implement source-specific CSV parsing
3. Add brand/model mappings for new sources
4. Update `BRAND_NORMALIZATION` and `MODEL_NORMALIZATION`
5. Test with `/api/ingestion/kaggle` endpoint

---

**Last Updated**: April 23, 2026  
**Version**: 1.0 (Initial Implementation)
