import json
import os
from datetime import datetime

import joblib
import numpy as np
import pandas as pd
from fastapi import FastAPI
from pydantic import BaseModel, Field

app = FastAPI(title="Used Car Inference Service", version="0.0.1")


class PredictionRequest(BaseModel):
    brand: str
    model: str
    year: int = Field(ge=1995, le=2026)
    kilometersDriven: int = Field(ge=0)
    fuelType: str
    transmission: str
    owners: int = Field(ge=1, le=8)
    location: str | None = None


class PredictionResponse(BaseModel):
    predictedPrice: float
    minPrice: float
    maxPrice: float
    confidence: float
    modelVersion: str


# Load trained model and calibration data at startup
model_path = os.path.join(os.path.dirname(__file__), "model", "used_car_price_model.pkl")
metrics_path = os.path.join(os.path.dirname(__file__), "model", "model_metrics.json")

try:
    trained_pipeline = joblib.load(model_path)
    with open(metrics_path, "r", encoding="utf-8") as metrics_file:
        model_metrics = json.load(metrics_file)
    print("[OK] Loaded calibrated RandomForest model")
except Exception as e:
    print(f"[Warning] Could not load model: {e}. Using fallback heuristic.")
    trained_pipeline = None
    model_metrics = {"modelVersion": "baseline-rule-v1", "validation_mape": 12.0}


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/predict", response_model=PredictionResponse)
def predict(payload: PredictionRequest):
    # Use ML model if available, otherwise fall back to heuristic
    if trained_pipeline is not None:
        return predict_with_ml(payload)
    else:
        return predict_with_heuristic(payload)


def predict_with_ml(payload: PredictionRequest):
    """Predict using trained RandomForest pipeline."""
    try:
        features = pd.DataFrame(
            [
                {
                    "brand": payload.brand.lower(),
                    "model": payload.model.lower(),
                    "fuelType": payload.fuelType.lower(),
                    "transmission": payload.transmission.lower(),
                    "location": (payload.location or "unknown").lower(),
                    "year": payload.year,
                    "kilometersDriven": payload.kilometersDriven,
                    "owners": payload.owners,
                }
            ]
        )

        preprocess = trained_pipeline.named_steps["preprocess"]
        model = trained_pipeline.named_steps["model"]
        transformed = preprocess.transform(features)

        predictions = np.array([tree.predict(transformed)[0] for tree in model.estimators_])
        target_transform = str(model_metrics.get("target_transform", "none"))
        if target_transform == "log1p":
            predictions = np.expm1(predictions)

        predicted_price = float(np.mean(predictions))
        tree_std = float(np.std(predictions))
        validation_mape = float(model_metrics.get("validation_mape", 12.0))

        # Blend model uncertainty with validation quality for a stable confidence score.
        relative_spread = tree_std / max(predicted_price, 1)
        confidence = 1.0 - (relative_spread * 1.8) - (validation_mape / 100.0 * 0.45)
        confidence = min(0.96, max(0.72, confidence))

        spread = max(predicted_price * 0.08, 30000)
        
        return PredictionResponse(
            predictedPrice=round(max(predicted_price, 80000), 2),
            minPrice=round(max(predicted_price - spread, 50000), 2),
            maxPrice=round(predicted_price + spread, 2),
            confidence=round(confidence, 2),
            modelVersion=str(model_metrics.get("modelVersion", "ml-rf-v2"))
        )
    except Exception as e:
        print(f"ML prediction error: {e}. Falling back to heuristic.")
        return predict_with_heuristic(payload)


def predict_with_heuristic(payload: PredictionRequest):
    """Fallback heuristic pricing logic."""
    BRAND_MULTIPLIER = {
        "maruti": 0.92,
        "hyundai": 0.97,
        "honda": 1.02,
        "toyota": 1.1,
        "bmw": 1.55,
        "audi": 1.6,
    }
    
    current_year = datetime.now().year
    car_age = max(current_year - payload.year, 0)

    base_price = 700000
    age_penalty = car_age * 55000
    km_penalty = payload.kilometersDriven * 1.6
    owner_penalty = (payload.owners - 1) * 25000

    fuel_bonus = 15000 if payload.fuelType.lower() in {"diesel", "electric"} else 0
    transmission_bonus = 20000 if payload.transmission.lower() == "automatic" else 0

    brand_multiplier = BRAND_MULTIPLIER.get(payload.brand.lower(), 1.0)

    raw = (base_price - age_penalty - km_penalty - owner_penalty + fuel_bonus + transmission_bonus)
    predicted = max(raw * brand_multiplier, 80000)

    spread = max(predicted * 0.08, 30000)

    return PredictionResponse(
        predictedPrice=round(predicted, 2),
        minPrice=round(predicted - spread, 2),
        maxPrice=round(predicted + spread, 2),
        confidence=0.75,
        modelVersion="baseline-rule-v1"
    )
