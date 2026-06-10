"""
Train a RandomForest model for used car price prediction.
This script generates richer synthetic data and saves a calibrated model bundle.
"""

from __future__ import annotations

import json
import os

import joblib
import numpy as np
import pandas as pd
from sklearn.compose import ColumnTransformer
from sklearn.ensemble import RandomForestRegressor
from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import OneHotEncoder


SEED = 42
np.random.seed(SEED)

N_SAMPLES = 1600
CURRENT_YEAR = 2026
DEFAULT_REAL_DATASET_PATH = os.path.join(os.path.dirname(__file__), "..", "cars_data_clean.csv")

BRAND_MULTIPLIER = {
    "maruti": 0.90,
    "hyundai": 0.96,
    "honda": 1.02,
    "toyota": 1.10,
    "ford": 0.88,
    "mahindra": 0.95,
    "tata": 0.93,
    "bmw": 1.52,
    "audi": 1.58,
    "mercedes": 1.62,
}

BRAND_MODELS = {
    "maruti": ["swift", "baleno", "wagon r", "alto", "dzire"],
    "hyundai": ["i20", "creta", "verna", "venue"],
    "honda": ["city", "amaze", "jazz"],
    "toyota": ["innova", "fortuner", "glanza", "etios"],
    "ford": ["ecosport", "figo", "endeavour"],
    "mahindra": ["xuv700", "scorpio", "thar", "bolero"],
    "tata": ["nexon", "punch", "harrier", "altroz"],
    "bmw": ["3 series", "x1", "5 series"],
    "audi": ["a4", "q3", "q5"],
    "mercedes": ["c class", "e class", "glc"],
}

BRANDS = list(BRAND_MULTIPLIER.keys())
FUEL_TYPES = ["petrol", "diesel", "electric", "hybrid"]
TRANSMISSIONS = ["manual", "automatic"]
LOCATIONS = ["delhi", "mumbai", "bangalore", "hyderabad", "pune", "kolkata", "chennai", "ahmedabad"]

LOCATION_FACTOR = {
    "delhi": 1.05,
    "mumbai": 1.08,
    "bangalore": 1.06,
    "hyderabad": 1.01,
    "pune": 1.00,
    "kolkata": 0.96,
    "chennai": 0.99,
    "ahmedabad": 0.97,
}

FUEL_BONUS = {
    "petrol": 0,
    "diesel": 14000,
    "electric": 85000,
    "hybrid": 32000,
}

TRANSMISSION_BONUS = {
    "manual": 0,
    "automatic": 22000,
}


def generate_dataset(sample_count: int) -> pd.DataFrame:
    """Create synthetic used-car listings with broader feature coverage."""
    brands = np.random.choice(BRANDS, sample_count, p=[0.18, 0.16, 0.11, 0.11, 0.07, 0.09, 0.10, 0.08, 0.06, 0.04])
    fuel_types = np.random.choice(FUEL_TYPES, sample_count, p=[0.62, 0.28, 0.03, 0.07])
    transmissions = np.random.choice(TRANSMISSIONS, sample_count, p=[0.68, 0.32])
    locations = np.random.choice(LOCATIONS, sample_count, p=[0.20, 0.19, 0.17, 0.12, 0.13, 0.10, 0.06, 0.03])
    years = np.random.randint(2004, CURRENT_YEAR + 1, sample_count)
    kilometers_driven = np.random.lognormal(mean=10.55, sigma=0.55, size=sample_count).astype(int)
    kilometers_driven = np.clip(kilometers_driven, 4000, 220000)
    owners = np.random.choice([1, 2, 3, 4], sample_count, p=[0.42, 0.36, 0.16, 0.06])

    rows = []
    for index in range(sample_count):
        year = int(years[index])
        age = max(CURRENT_YEAR - year, 0)
        km_value = int(kilometers_driven[index])
        owner_count = int(owners[index])
        brand = str(brands[index])
        fuel_type = str(fuel_types[index])
        transmission = str(transmissions[index])
        location = str(locations[index])
        model = np.random.choice(BRAND_MODELS.get(brand, ["generic"]))

        base_price = 890000
        age_penalty = age * 51000
        km_penalty = km_value * 1.42
        owner_penalty = max(owner_count - 1, 0) * 24000

        brand_multiplier = BRAND_MULTIPLIER.get(brand, 1.0)
        location_multiplier = LOCATION_FACTOR.get(location, 1.0)
        fuel_bonus = FUEL_BONUS.get(fuel_type, 0)
        transmission_bonus = TRANSMISSION_BONUS.get(transmission, 0)

        premium_age_bonus = 0
        if brand in {"bmw", "audi", "mercedes"} and age <= 4:
            premium_age_bonus = 42000

        city_demand_bonus = 0
        if location in {"mumbai", "bangalore", "delhi"} and brand in {"bmw", "audi", "mercedes", "toyota"}:
            city_demand_bonus = 28000

        price = base_price - age_penalty - km_penalty - owner_penalty + fuel_bonus + transmission_bonus + premium_age_bonus + city_demand_bonus
        price = max(price * brand_multiplier * location_multiplier, 85000)

        # Add moderate multiplicative noise so the model learns smoother boundaries.
        noise = np.random.normal(1.0, 0.055)
        price = max(price * noise, 60000)

        rows.append(
            {
                "brand": brand,
                "model": model,
                "fuelType": fuel_type,
                "transmission": transmission,
                "location": location,
                "year": year,
                "kilometersDriven": km_value,
                "owners": owner_count,
                "price": round(price, 2),
            }
        )

    return pd.DataFrame(rows)


def build_pipeline() -> Pipeline:
    categorical_features = ["brand", "model", "fuelType", "transmission", "location"]
    numeric_features = ["year", "kilometersDriven", "owners"]

    preprocess = ColumnTransformer(
        transformers=[
            ("categorical", OneHotEncoder(handle_unknown="ignore"), categorical_features),
            ("numeric", "passthrough", numeric_features),
        ]
    )

    regressor = RandomForestRegressor(
        n_estimators=180,
        max_depth=18,
        min_samples_split=4,
        min_samples_leaf=2,
        random_state=SEED,
        n_jobs=-1,
    )

    return Pipeline([
        ("preprocess", preprocess),
        ("model", regressor),
    ])


def _first_existing_column(frame: pd.DataFrame, candidates: list[str]) -> str | None:
    for column_name in candidates:
        if column_name in frame.columns:
            return column_name
    return None


def _parse_owners(value: object) -> float:
    if value is None or (isinstance(value, float) and np.isnan(value)):
        return np.nan

    text = str(value).strip().lower()
    if not text:
        return np.nan

    if text.isdigit():
        return float(int(text))

    tokens = text.replace("-", " ").replace("_", " ").split()
    for token in tokens:
        if token.isdigit():
            return float(int(token))

    if "first" in text:
        return 1.0
    if "second" in text:
        return 2.0
    if "third" in text:
        return 3.0
    if "fourth" in text:
        return 4.0
    if "unregistered" in text:
        return 1.0

    return np.nan


def load_real_dataset(csv_path: str) -> pd.DataFrame:
    frame = pd.read_csv(csv_path, low_memory=False)

    brand_col = _first_existing_column(frame, ["brand", "Brand"])
    model_col = _first_existing_column(frame, ["model", "Model", "Model_name"])
    fuel_col = _first_existing_column(frame, ["fuelType", "fuel_type", "Fuel_Type", "Fuel Type"])
    transmission_col = _first_existing_column(frame, ["transmission", "Transmission"])
    location_col = _first_existing_column(frame, ["location", "Location", "city", "City"])
    year_col = _first_existing_column(frame, ["year", "Year"])
    km_col = _first_existing_column(frame, ["kilometersDriven", "kilometers_driven", "Kilometers_Driven", "Kilometers Driven"])
    owners_col = _first_existing_column(frame, ["owners", "owner", "Owner", "Owners"])
    price_col = _first_existing_column(frame, ["price", "Price", "Selling_Price", "listed_price"])

    required = {
        "brand": brand_col,
        "model": model_col,
        "fuel": fuel_col,
        "transmission": transmission_col,
        "location": location_col,
        "year": year_col,
        "kilometers": km_col,
        "owners": owners_col,
        "price": price_col,
    }
    missing = [key for key, value in required.items() if value is None]
    if missing:
        raise ValueError(f"Missing required columns in real dataset: {', '.join(missing)}")

    dataset = pd.DataFrame(
        {
            "brand": frame[brand_col].astype(str).str.strip().str.lower(),
            "model": frame[model_col].astype(str).str.strip().str.lower(),
            "fuelType": frame[fuel_col].astype(str).str.strip().str.lower(),
            "transmission": frame[transmission_col].astype(str).str.strip().str.lower(),
            "location": frame[location_col].astype(str).str.strip().str.lower(),
            "year": pd.to_numeric(frame[year_col], errors="coerce"),
            "kilometersDriven": pd.to_numeric(frame[km_col], errors="coerce"),
            "owners": frame[owners_col].apply(_parse_owners),
            "price": pd.to_numeric(frame[price_col], errors="coerce"),
        }
    )

    fuel_map = {
        "petrol": "petrol",
        "diesel": "diesel",
        "cng": "cng",
        "electric": "electric",
        "ev": "electric",
        "hybrid": "hybrid",
        "petrol/cng": "cng",
    }
    transmission_map = {
        "manual": "manual",
        "automatic": "automatic",
        "auto": "automatic",
        "cvt": "automatic",
    }

    dataset["fuelType"] = dataset["fuelType"].map(fuel_map)
    dataset["transmission"] = dataset["transmission"].map(transmission_map)

    dataset["brand"] = dataset["brand"].str.replace("maruti suzuki", "maruti", regex=False)
    dataset["model"] = dataset.apply(
        lambda row: row["model"].replace(f"{row['brand']} ", "", 1)
        if isinstance(row["model"], str) and isinstance(row["brand"], str)
        else row["model"],
        axis=1,
    )
    dataset["location"] = dataset["location"].replace({"nan": "unknown", "": "unknown"}).fillna("unknown")

    dataset = dataset.dropna()
    dataset = dataset[(dataset["year"] >= 1995) & (dataset["year"] <= CURRENT_YEAR)]
    dataset = dataset[(dataset["kilometersDriven"] >= 0) & (dataset["owners"] >= 1) & (dataset["owners"] <= 8)]
    dataset = dataset[dataset["price"] > 0]

    dataset["year"] = dataset["year"].astype(int)
    dataset["kilometersDriven"] = dataset["kilometersDriven"].astype(int)
    dataset["owners"] = dataset["owners"].astype(int)
    dataset["price"] = dataset["price"].astype(float)

    return dataset


def filter_price_outliers(dataset: pd.DataFrame) -> pd.DataFrame:
    """Remove extreme price outliers globally and within each brand."""
    if dataset.empty:
        return dataset

    # Global clipping to remove clearly invalid tails.
    global_low = dataset["price"].quantile(0.005)
    global_high = dataset["price"].quantile(0.995)
    filtered = dataset[(dataset["price"] >= global_low) & (dataset["price"] <= global_high)].copy()

    # Brand-level robust IQR filtering.
    keep_mask = np.ones(len(filtered), dtype=bool)
    for brand, group in filtered.groupby("brand"):
        if len(group) < 50:
            continue
        q1 = group["price"].quantile(0.25)
        q3 = group["price"].quantile(0.75)
        iqr = q3 - q1
        lower = max(q1 - 2.0 * iqr, 50000)
        upper = q3 + 2.0 * iqr
        idx = group.index
        keep_mask[filtered.index.get_indexer(idx)] = (group["price"] >= lower) & (group["price"] <= upper)

    return filtered[keep_mask].copy()


def train_and_evaluate(
    x_train: pd.DataFrame,
    y_train: pd.Series,
    x_validation: pd.DataFrame,
    y_validation: pd.Series,
    target_transform: str,
) -> tuple[Pipeline, dict]:
    pipeline = build_pipeline()

    if target_transform == "log1p":
        transformed_target = np.log1p(y_train)
    else:
        transformed_target = y_train

    pipeline.fit(x_train, transformed_target)

    preprocess = pipeline.named_steps["preprocess"]
    model = pipeline.named_steps["model"]
    transformed_validation = preprocess.transform(x_validation)
    tree_predictions = np.array([tree.predict(transformed_validation) for tree in model.estimators_])

    if target_transform == "log1p":
        tree_predictions = np.expm1(tree_predictions)

    validation_predictions = np.mean(tree_predictions, axis=0)
    validation_predictions = np.clip(validation_predictions, 50000, None)

    mae = mean_absolute_error(y_validation, validation_predictions)
    rmse = float(np.sqrt(mean_squared_error(y_validation, validation_predictions)))
    mape = float(np.mean(np.abs((y_validation - validation_predictions) / np.maximum(y_validation, 1))) * 100)
    r2 = r2_score(y_validation, validation_predictions)

    metrics = {
        "target_transform": target_transform,
        "validation_mae": float(mae),
        "validation_rmse": float(rmse),
        "validation_mape": float(mape),
        "validation_r2": float(r2),
    }
    return pipeline, metrics


def main() -> None:
    real_dataset_path = os.getenv("REAL_DATASET_PATH", DEFAULT_REAL_DATASET_PATH)
    dataset_source = "synthetic"

    if os.path.exists(real_dataset_path):
        print(f"Loading real dataset from: {real_dataset_path}")
        dataset = load_real_dataset(real_dataset_path)
        dataset_source = "real-csv"
        print(f"Loaded {len(dataset)} cleaned rows from real dataset")
    else:
        print(f"Generating {N_SAMPLES} synthetic car listings...")
        dataset = generate_dataset(N_SAMPLES)

    if dataset_source == "real-csv":
        before_rows = len(dataset)
        dataset = filter_price_outliers(dataset)
        after_rows = len(dataset)
        print(f"Applied outlier filtering: kept {after_rows}/{before_rows} rows")

    feature_columns = ["brand", "model", "fuelType", "transmission", "location", "year", "kilometersDriven", "owners"]
    target_column = "price"

    train_frame, validation_frame = train_test_split(dataset, test_size=0.2, random_state=SEED)
    x_train = train_frame[feature_columns]
    y_train = train_frame[target_column]
    x_validation = validation_frame[feature_columns]
    y_validation = validation_frame[target_column]

    print("Training candidate model: raw-price target...")
    raw_pipeline, raw_metrics = train_and_evaluate(
        x_train,
        y_train,
        x_validation,
        y_validation,
        target_transform="none",
    )

    print("Training candidate model: log-price target...")
    log_pipeline, log_metrics = train_and_evaluate(
        x_train,
        y_train,
        x_validation,
        y_validation,
        target_transform="log1p",
    )

    # Primary ranking: lower MAPE, then lower RMSE.
    raw_rank = (raw_metrics["validation_mape"], raw_metrics["validation_rmse"])
    log_rank = (log_metrics["validation_mape"], log_metrics["validation_rmse"])

    if log_rank < raw_rank:
        selected_pipeline = log_pipeline
        selected_metrics = log_metrics
        selected_name = "log-price"
    else:
        selected_pipeline = raw_pipeline
        selected_metrics = raw_metrics
        selected_name = "raw-price"

    os.makedirs("model", exist_ok=True)
    joblib.dump(selected_pipeline, "model/used_car_price_model.pkl")

    metrics = {
        "modelVersion": "ml-rf-v4-auto",
        "dataset_source": dataset_source,
        "dataset_path": real_dataset_path if dataset_source == "real-csv" else "generated",
        "selected_candidate": selected_name,
        "target_transform": selected_metrics["target_transform"],
        "candidate_metrics": {
            "raw_price": {
                "target_transform": raw_metrics["target_transform"],
                "validation_mae": round(raw_metrics["validation_mae"], 2),
                "validation_rmse": round(raw_metrics["validation_rmse"], 2),
                "validation_mape": round(raw_metrics["validation_mape"], 2),
                "validation_r2": round(raw_metrics["validation_r2"], 4),
            },
            "log_price": {
                "target_transform": log_metrics["target_transform"],
                "validation_mae": round(log_metrics["validation_mae"], 2),
                "validation_rmse": round(log_metrics["validation_rmse"], 2),
                "validation_mape": round(log_metrics["validation_mape"], 2),
                "validation_r2": round(log_metrics["validation_r2"], 4),
            },
        },
        "seed": SEED,
        "training_samples": len(train_frame),
        "validation_samples": len(validation_frame),
        "validation_mae": round(float(selected_metrics["validation_mae"]), 2),
        "validation_rmse": round(float(selected_metrics["validation_rmse"]), 2),
        "validation_mape": round(float(selected_metrics["validation_mape"]), 2),
        "validation_r2": round(float(selected_metrics["validation_r2"]), 4),
        "feature_columns": feature_columns,
    }

    with open("model/model_metrics.json", "w", encoding="utf-8") as metrics_file:
        json.dump(metrics, metrics_file, indent=2)

    print("✅ Model saved to model/used_car_price_model.pkl")
    print("✅ Metrics saved to model/model_metrics.json")
    print(f"✅ Selected candidate: {selected_name}")
    print("\nValidation Performance:")
    print(f"  R² Score: {selected_metrics['validation_r2']:.3f}")
    print(f"  MAE: ₹{selected_metrics['validation_mae']:,.0f}")
    print(f"  RMSE: ₹{selected_metrics['validation_rmse']:,.0f}")
    print(f"  MAPE: {selected_metrics['validation_mape']:.2f}%")

    sample = x_validation.head(5)
    preprocess = selected_pipeline.named_steps["preprocess"]
    model = selected_pipeline.named_steps["model"]
    sample_transformed = preprocess.transform(sample)
    sample_tree_predictions = np.array([tree.predict(sample_transformed) for tree in model.estimators_])
    if selected_metrics["target_transform"] == "log1p":
        sample_tree_predictions = np.expm1(sample_tree_predictions)
    sample_predictions = np.mean(sample_tree_predictions, axis=0)
    print("\nSample predictions:")
    for index, (actual_price, predicted_price) in enumerate(zip(y_validation.head(5), sample_predictions), start=1):
        print(f"  #{index}: actual=₹{actual_price:,.0f}, predicted=₹{predicted_price:,.0f}")


if __name__ == "__main__":
    main()
