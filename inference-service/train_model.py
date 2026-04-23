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
    categorical_features = ["brand", "fuelType", "transmission", "location"]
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


def main() -> None:
    print(f"Generating {N_SAMPLES} synthetic car listings...")
    dataset = generate_dataset(N_SAMPLES)

    feature_columns = ["brand", "fuelType", "transmission", "location", "year", "kilometersDriven", "owners"]
    target_column = "price"

    train_frame, validation_frame = train_test_split(dataset, test_size=0.2, random_state=SEED)
    x_train = train_frame[feature_columns]
    y_train = train_frame[target_column]
    x_validation = validation_frame[feature_columns]
    y_validation = validation_frame[target_column]

    pipeline = build_pipeline()

    print("Training calibrated RandomForest pipeline...")
    pipeline.fit(x_train, y_train)

    validation_predictions = pipeline.predict(x_validation)
    validation_mae = mean_absolute_error(y_validation, validation_predictions)
    validation_rmse = float(np.sqrt(mean_squared_error(y_validation, validation_predictions)))
    validation_mape = float(np.mean(np.abs((y_validation - validation_predictions) / y_validation)) * 100)
    validation_r2 = r2_score(y_validation, validation_predictions)

    os.makedirs("model", exist_ok=True)
    joblib.dump(pipeline, "model/used_car_price_model.pkl")

    metrics = {
        "modelVersion": "ml-rf-v2",
        "seed": SEED,
        "training_samples": len(train_frame),
        "validation_samples": len(validation_frame),
        "validation_mae": round(float(validation_mae), 2),
        "validation_rmse": round(float(validation_rmse), 2),
        "validation_mape": round(validation_mape, 2),
        "validation_r2": round(float(validation_r2), 4),
        "feature_columns": feature_columns,
    }

    with open("model/model_metrics.json", "w", encoding="utf-8") as metrics_file:
        json.dump(metrics, metrics_file, indent=2)

    print("✅ Model saved to model/used_car_price_model.pkl")
    print("✅ Metrics saved to model/model_metrics.json")
    print("\nValidation Performance:")
    print(f"  R² Score: {validation_r2:.3f}")
    print(f"  MAE: ₹{validation_mae:,.0f}")
    print(f"  RMSE: ₹{validation_rmse:,.0f}")
    print(f"  MAPE: {validation_mape:.2f}%")

    sample = x_validation.head(5)
    sample_predictions = pipeline.predict(sample)
    print("\nSample predictions:")
    for index, (actual_price, predicted_price) in enumerate(zip(y_validation.head(5), sample_predictions), start=1):
        print(f"  #{index}: actual=₹{actual_price:,.0f}, predicted=₹{predicted_price:,.0f}")


if __name__ == "__main__":
    main()
