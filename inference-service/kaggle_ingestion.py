"""
Kaggle data ingestion module for Used Car Price Prediction.
Downloads used car datasets from Kaggle and normalizes them for the ML pipeline.
"""

import os
import hashlib
import json
from pathlib import Path
from datetime import datetime
from typing import Dict, List, Tuple, Optional
import logging

import pandas as pd
import requests
import math

logger = logging.getLogger(__name__)
logging.basicConfig(level=logging.INFO, format='%(asctime)s - %(name)s - %(levelname)s - %(message)s')


class CarDataIngestion:
    """Handles local CSV and optional Kaggle dataset download for used car data."""

    # Kaggle dataset identifiers
    DATASETS = {
        'used_cars_india': 'nehalbirpatel/used-car-price-prediction',
        'car_price_prediction': 'avikaslipal/used-cars-price-prediction-dataset',
    }

    # Data directory
    DATA_DIR = Path(__file__).parent / 'data'
    RAW_DATA_DIR = DATA_DIR / 'raw'
    CURATED_DATA_DIR = DATA_DIR / 'curated'

    # Brand normalization mapping (source variations -> canonical)
    BRAND_NORMALIZATION = {
        'maruti suzuki': 'Maruti',
        'maruti': 'Maruti',
        'maruti-suzuki': 'Maruti',
        'hyundai': 'Hyundai',
        'honda': 'Honda',
        'toyota': 'Toyota',
        'tata': 'Tata',
        'mahindra': 'Mahindra',
        'mahindra & mahindra': 'Mahindra',
        'kia': 'Kia',
        'renault': 'Renault',
        'skoda': 'Skoda',
        'volkswagen': 'Volkswagen',
        'bmw': 'BMW',
        'audi': 'Audi',
    }

    # Model mapping by brand (source -> canonical)
    MODEL_NORMALIZATION = {
        'Maruti': {
            'swift': 'Swift',
            'baleno': 'Baleno',
            'wagon r': 'Wagon R',
            'wagon-r': 'Wagon R',
            'dzire': 'Swift',  # Similar segment
            'alto': 'Swift',   # Budget segment
            'alto k10': 'Swift',
        },
        'Hyundai': {
            'i20': 'i20',
            'creta': 'Creta',
            'verna': 'Verna',
            'venue': 'Creta',  # Similar segment
            'eon': 'i20',      # Budget segment
        },
        'Honda': {
            'city': 'City',
            'amaze': 'Amaze',
            'jazz': 'Jazz',
            'accord': 'City',  # Similar segment
        },
        'Toyota': {
            'innova': 'Innova',
            'fortuner': 'Fortuner',
            'glanza': 'Glanza',
            'etios': 'Glanza',  # Similar segment
            'corolla': 'City',  # Similar segment
        },
        'Tata': {
            'nexon': 'Nexon',
            'punch': 'Punch',
            'harrier': 'Harrier',
            'safari': 'Harrier',  # Similar segment
            'altroz': 'Punch',    # Premium hatchback
        },
        'Mahindra': {
            'xuv700': 'XUV700',
            'xuv 700': 'XUV700',
            'xuv700 w12': 'XUV700',
            'scorpio': 'Scorpio',
            'thar': 'Thar',
            'bolero': 'Scorpio',  # Similar segment
        },
        'Kia': {
            'seltos': 'Seltos',
            'sonet': 'Sonet',
            'niro': 'Seltos',  # Similar segment
        },
        'Renault': {
            'kwid': 'Kwid',
            'kiger': 'Kiger',
            'duster': 'Kiger',  # Similar segment
        },
        'Skoda': {
            'slavia': 'Slavia',
            'kushaq': 'Kushaq',
            'octavia': 'Slavia',  # Similar segment
        },
        'Volkswagen': {
            'polo': 'Polo',
            'virtus': 'Virtus',
            'vento': 'Virtus',  # Similar segment
        },
        'BMW': {
            '3 series': '3 Series',
            '3series': '3 Series',
            '3-series': '3 Series',
            'x1': 'X1',
            'x-1': 'X1',
            'x 1': 'X1',
            '5 series': '3 Series',  # Fallback to similar
        },
        'Audi': {
            'a4': 'A4',
            'a-4': 'A4',
            'a 4': 'A4',
            'q3': 'Q3',
            'q-3': 'Q3',
            'q 3': 'Q3',
            'q5': 'Q3',  # Similar segment
        },
    }

    # Fuel type normalization
    FUEL_NORMALIZATION = {
        'petrol': 'Petrol',
        'diesel': 'Diesel',
        'cng': 'CNG',
        'lpg': 'LPG',
        'electric': 'Electric',
        'hybrid': 'Hybrid',
        'petrol (cng)': 'CNG',
        'petrol/cng': 'CNG',
    }

    # Transmission normalization
    TRANSMISSION_NORMALIZATION = {
        'manual': 'Manual',
        'automatic': 'Automatic',
        'auto': 'Automatic',
        'cvt': 'Automatic',
    }

    def __init__(self, backend_url: str = 'http://localhost:8082'):
        """
        Initialize ingestion client.
        
        Args:
            backend_url: Base URL of the backend API
        """
        self.backend_url = backend_url.rstrip('/')
        self.api_client = None
        self._create_directories()

    def _ensure_kaggle_client(self):
        """Create and authenticate Kaggle client only when download is requested."""
        if self.api_client is not None:
            return
        try:
            from kaggle.api.kaggle_api_extended import KaggleApi
        except Exception as exc:
            raise RuntimeError("Kaggle package is not installed. Run: pip install kaggle") from exc
        self.api_client = KaggleApi()
        self.api_client.authenticate()

    def _create_directories(self):
        """Create necessary data directories."""
        self.RAW_DATA_DIR.mkdir(parents=True, exist_ok=True)
        self.CURATED_DATA_DIR.mkdir(parents=True, exist_ok=True)

    def download_kaggle_dataset(self, dataset_key: str, extract: bool = True) -> Path:
        """
        Download dataset from Kaggle.
        
        Args:
            dataset_key: Kaggle dataset identifier (e.g., 'nehalbirpatel/used-car-price-prediction')
            extract: Whether to extract compressed files
            
        Returns:
            Path to downloaded files
        """
        logger.info(f"Downloading Kaggle dataset: {dataset_key}")
        try:
            self._ensure_kaggle_client()
            self.api_client.dataset_download_files(
                dataset_key,
                path=str(self.RAW_DATA_DIR),
                unzip=extract
            )
            logger.info(f"Successfully downloaded {dataset_key}")
            return self.RAW_DATA_DIR
        except Exception as e:
            logger.error(f"Failed to download dataset {dataset_key}: {e}")
            raise

    def find_csv_files(self, directory: Path = None) -> List[Path]:
        """Find all CSV files in the data directory."""
        if directory is None:
            directory = self.RAW_DATA_DIR
        return list(directory.glob('**/*.csv'))

    def normalize_brand(self, brand: str) -> Optional[str]:
        """Normalize brand name to canonical form."""
        if not brand:
            return None
        normalized = brand.strip().lower()
        return self.BRAND_NORMALIZATION.get(normalized)

    def normalize_model(self, brand: str, model: str) -> Optional[str]:
        """Normalize model name to canonical form based on brand."""
        if not brand or not model:
            return None
        canonical_brand = self.normalize_brand(brand)
        if not canonical_brand or canonical_brand not in self.MODEL_NORMALIZATION:
            return None

        model_lower = model.strip().lower()
        brand_lower = (brand or "").strip().lower()
        if model_lower.startswith(brand_lower + " "):
            model_lower = model_lower[len(brand_lower) + 1 :]

        brand_models = self.MODEL_NORMALIZATION[canonical_brand]
        direct = brand_models.get(model_lower)
        if direct:
            return direct

        # Fallback: partial key matching for values like "wagon r lxi cng" -> "wagon r"
        for source_model_key, canonical_model in brand_models.items():
            if source_model_key in model_lower:
                return canonical_model
        return None

    def normalize_fuel_type(self, fuel: str) -> Optional[str]:
        """Normalize fuel type."""
        if not fuel:
            return None
        return self.FUEL_NORMALIZATION.get(fuel.strip().lower())

    def normalize_transmission(self, transmission: str) -> Optional[str]:
        """Normalize transmission type."""
        if not transmission:
            return None
        return self.TRANSMISSION_NORMALIZATION.get(transmission.strip().lower())

    def compute_checksum(self, row_dict: Dict) -> str:
        """Compute SHA256 checksum for a listing row."""
        row_str = json.dumps(row_dict, sort_keys=True)
        return hashlib.sha256(row_str.encode()).hexdigest()

    def _json_safe(self, value):
        """Convert pandas/float NaN values to None for JSON serialization."""
        if value is None:
            return None
        if isinstance(value, float) and math.isnan(value):
            return None
        if isinstance(value, dict):
            return {k: self._json_safe(v) for k, v in value.items()}
        if isinstance(value, list):
            return [self._json_safe(v) for v in value]
        return value

    def load_and_normalize_csv(self, csv_path: Path, source_name: str = 'Kaggle') -> Tuple[List[Dict], List[Dict]]:
        """
        Load and normalize CSV data into canonical format.
        
        Args:
            csv_path: Path to CSV file
            source_name: Name of data source
            
        Returns:
            Tuple of (normalized_records, failed_records)
        """
        logger.info(f"Loading and normalizing CSV: {csv_path}")
        normalized_records = []
        failed_records = []

        try:
            df = pd.read_csv(csv_path)
            logger.info(f"Loaded {len(df)} rows from {csv_path.name}")

            for _, row in df.iterrows():
                try:
                    # Extract and normalize key fields
                    brand = self.normalize_brand(row.get('brand') or row.get('Brand') or row.get('Company'))
                    model = self.normalize_model(
                        row.get('brand') or row.get('Brand') or row.get('Company'),
                        row.get('model') or row.get('Model') or row.get('Model_name')
                    )

                    if not brand or not model:
                        failed_records.append({
                            'reason': f'Could not normalize brand={row.get("brand")} or model={row.get("model")}',
                            'raw_data': row.to_dict()
                        })
                        continue

                    # Normalize other fields
                    year = int(row.get('year') or row.get('Year') or 2020)
                    km_driven = int(row.get('kilometers_driven') or row.get('Kilometers_Driven') or row.get('Kilometers Driven') or 0)
                    fuel = self.normalize_fuel_type(row.get('fuel_type') or row.get('Fuel_Type') or row.get('Fuel Type'))
                    transmission = self.normalize_transmission(row.get('transmission') or row.get('Transmission'))
                    owner = int(row.get('owner') or row.get('Owner') or row.get('Owners') or 1)
                    city = str(row.get('city') or row.get('City') or 'Unknown').strip()
                    price = float(row.get('price') or row.get('Price') or row.get('Selling_Price') or row.get('listed_price') or 0)

                    if not fuel or not transmission or price <= 0:
                        failed_records.append({
                            'reason': f'Missing/invalid fuel={fuel}, transmission={transmission}, price={price}',
                            'raw_data': row.to_dict()
                        })
                        continue

                    raw_row = self._json_safe(row.to_dict())
                    normalized_record = {
                        'source_name': source_name,
                        'brand': brand,
                        'model': model,
                        'manufacture_year': year,
                        'kilometers_driven': km_driven,
                        'fuel_type': fuel,
                        'transmission': transmission,
                        'owners': owner,
                        'city': city,
                        'listed_price': price,
                        'raw_data': json.dumps(raw_row)
                    }

                    normalized_record['checksum'] = self.compute_checksum(normalized_record)
                    normalized_records.append(normalized_record)

                except Exception as e:
                    logger.warning(f"Failed to normalize row: {e}")
                    failed_records.append({
                        'reason': str(e),
                        'raw_data': self._json_safe(row.to_dict())
                    })

            logger.info(f"Normalized: {len(normalized_records)} records, Failed: {len(failed_records)} records")
            return normalized_records, failed_records

        except Exception as e:
            logger.error(f"Error loading CSV {csv_path}: {e}")
            raise

    def send_ingestion_request(self, normalized_records: List[Dict], failed_records: List[Dict], batch_size: int = 1000) -> bool:
        """
        Send normalized records to backend for ingestion.
        
        Args:
            normalized_records: List of normalized car listings
            failed_records: List of failed/rejected records
            
        Returns:
            True if ingestion successful, False otherwise
        """
        if not normalized_records:
            logger.warning("No normalized records to ingest")
            return False

        endpoint = f"{self.backend_url}/api/ingestion/kaggle"
        source_name = normalized_records[0].get('source_name', 'Kaggle')

        total = len(normalized_records)
        all_ok = True

        try:
            for start in range(0, total, batch_size):
                end = min(start + batch_size, total)
                chunk = [self._json_safe(item) for item in normalized_records[start:end]]
                # Send failed records only in the first request to avoid duplication.
                failed_chunk = [self._json_safe(item) for item in failed_records] if start == 0 else []
                payload = {
                    'source_name': source_name,
                    'listings': chunk,
                    'failed_listings': failed_chunk,
                    'ingestion_timestamp': datetime.now().isoformat()
                }

                logger.info(f"Sending records {start + 1}-{end} of {total} to backend")
                response = requests.post(endpoint, json=payload, timeout=120)
                response.raise_for_status()
                result = response.json()
                if not result.get('success', False):
                    logger.error(f"Backend returned failure for batch {start + 1}-{end}: {result}")
                    all_ok = False

            return all_ok

        except requests.exceptions.RequestException as e:
            logger.error(f"Failed to send ingestion request: {e}")
            return False


def main():
    """Main ingestion workflow."""
    import sys

    logger.info("Starting Kaggle data ingestion workflow")

    try:
        ingestion = CarDataIngestion(
            backend_url=os.getenv('BACKEND_URL', 'http://localhost:8082')
        )

        # Download primary dataset
        dataset_key = 'nehalbirpatel/used-car-price-prediction'
        logger.info(f"Attempting to download: {dataset_key}")
        
        try:
            data_dir = ingestion.download_kaggle_dataset(dataset_key)
            csv_files = ingestion.find_csv_files(data_dir)
            
            if not csv_files:
                logger.error("No CSV files found after download")
                sys.exit(1)

            logger.info(f"Found {len(csv_files)} CSV files")

            for csv_file in csv_files:
                logger.info(f"Processing: {csv_file}")
                normalized, failed = ingestion.load_and_normalize_csv(csv_file)
                success = ingestion.send_ingestion_request(normalized, failed)
                
                if not success:
                    logger.warning(f"Failed to ingest data from {csv_file}")

        except Exception as e:
            logger.error(f"Dataset download failed: {e}. Continuing with manual setup instructions.")
            logger.info("To manually set up Kaggle data:")
            logger.info("1. Visit: https://www.kaggle.com/datasets/nehalbirpatel/used-car-price-prediction")
            logger.info("2. Download the CSV file")
            logger.info("3. Place in: inference-service/data/raw/")
            logger.info("4. Run this script again")

        logger.info("Kaggle ingestion workflow completed")

    except Exception as e:
        logger.error(f"Fatal error: {e}", exc_info=True)
        sys.exit(1)


if __name__ == '__main__':
    main()

# Backward compatibility for existing imports.
KaggleCarDataIngestion = CarDataIngestion
