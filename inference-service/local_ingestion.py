"""
Local-first data ingestion entrypoint.
Uses a local CSV by default and keeps Kaggle download optional.
"""

import os
from pathlib import Path

from kaggle_ingestion import KaggleCarDataIngestion


class LocalCarDataIngestion(KaggleCarDataIngestion):
    """Backward-compatible alias for local-first ingestion workflows."""


def _resolve_default_csv_path() -> Path:
    # Repository root is parent of inference-service
    return Path(__file__).resolve().parent.parent / "cars_data_clean.csv"


def main():
    ingestion = LocalCarDataIngestion(
        backend_url=os.getenv("BACKEND_URL", "http://localhost:8082")
    )

    use_kaggle = os.getenv("USE_KAGGLE_DOWNLOAD", "false").strip().lower() == "true"
    source_name = os.getenv("INGESTION_SOURCE_NAME", "LocalCSV")

    if use_kaggle:
        dataset_key = os.getenv(
            "KAGGLE_DATASET_KEY",
            "nehalbirpatel/used-car-price-prediction"
        )
        data_dir = ingestion.download_kaggle_dataset(dataset_key)
        csv_files = ingestion.find_csv_files(data_dir)
        for csv_file in csv_files:
            normalized, failed = ingestion.load_and_normalize_csv(csv_file, source_name="Kaggle")
            ingestion.send_ingestion_request(normalized, failed, batch_size=500)
        return

    csv_path = Path(os.getenv("LOCAL_CSV_PATH", str(_resolve_default_csv_path())))
    if not csv_path.exists():
        raise FileNotFoundError(
            f"Local CSV not found at {csv_path}. Set LOCAL_CSV_PATH to your CSV file path."
        )

    normalized, failed = ingestion.load_and_normalize_csv(csv_path, source_name=source_name)
    success = ingestion.send_ingestion_request(normalized, failed, batch_size=500)
    print(f"normalized={len(normalized)} failed={len(failed)} ingestion_success={success}")


if __name__ == "__main__":
    main()
