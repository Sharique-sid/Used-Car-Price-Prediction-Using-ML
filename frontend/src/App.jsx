import { useEffect, useState } from "react";
import { checkApiHealth, createPrediction } from "./apiClient";

const defaultForm = {
  brand: "Maruti",
  model: "Swift",
  year: 2019,
  kilometersDriven: 45000,
  fuelType: "Petrol",
  transmission: "Manual",
  owners: 1,
  location: "Bangalore"
};

function App() {
  const [form, setForm] = useState(defaultForm);
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [validationErrors, setValidationErrors] = useState({});
  const [loading, setLoading] = useState(false);
  const [apiStatus, setApiStatus] = useState("checking");

  const refreshApiStatus = async () => {
    setApiStatus("checking");
    const healthy = await checkApiHealth();
    setApiStatus(healthy ? "connected" : "unavailable");
  };

  useEffect(() => {
    refreshApiStatus();
  }, []);

  const setField = (key, value) => {
    setForm((prev) => ({ ...prev, [key]: value }));
    setValidationErrors((prev) => {
      if (!prev[key]) {
        return prev;
      }

      const next = { ...prev };
      delete next[key];
      return next;
    });
  };

  const validateForm = () => {
    const nextErrors = {};

    if (!String(form.brand).trim()) {
      nextErrors.brand = "Brand is required.";
    }
    if (!String(form.model).trim()) {
      nextErrors.model = "Model is required.";
    }
    if (!Number.isFinite(form.year) || form.year < 1995 || form.year > 2026) {
      nextErrors.year = "Year must be between 1995 and 2026.";
    }
    if (!Number.isFinite(form.kilometersDriven) || form.kilometersDriven < 0) {
      nextErrors.kilometersDriven = "Kilometers must be 0 or more.";
    }
    if (!Number.isFinite(form.owners) || form.owners < 1 || form.owners > 5) {
      nextErrors.owners = "Owners must be between 1 and 5.";
    }

    setValidationErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  };

  const resetForm = () => {
    setForm(defaultForm);
    setResult(null);
    setError("");
    setValidationErrors({});
  };

  const submit = async (event) => {
    event.preventDefault();

    if (!validateForm()) {
      return;
    }

    setLoading(true);
    setError("");
    setResult(null);

    try {
      const payload = await createPrediction({ ...form, location: String(form.location ?? "").trim() });
      setResult(payload);
    } catch (e) {
      if (e instanceof Error && (e.message.includes("500") || e.message.includes("504"))) {
        setError("Servers are waking up from sleep. This usually takes about 60 seconds on the free tier. Please wait a moment and click predict again!");
      } else {
        setError(e instanceof Error ? e.message : "Unexpected error while calling prediction API.");
      }
    } finally {
      setLoading(false);
    }
  };

  const formatINR = (value) =>
    new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 }).format(value);

  const isApiConnected = apiStatus === "connected";
  const canSubmit = isApiConnected && !loading;

  return (
    <div className="app-shell">
      <div className="status-row">
        <span className={`api-pill ${apiStatus}`}>
          API: {apiStatus === "checking" ? "Checking" : apiStatus === "connected" ? "Connected" : "Unavailable"}
        </span>
        <button type="button" className="mini-btn" onClick={refreshApiStatus} disabled={loading || apiStatus === "checking"}>
          Recheck
        </button>
      </div>

      <h1 className="title">Used Car Price Predictor</h1>
      <p className="subtitle">Data-driven pricing assistant with confidence range and explainability.</p>

      {!isApiConnected && apiStatus !== "checking" && (
        <p className="status-banner warning">
          Backend API is unavailable. Start backend on port 8082 and click Recheck.
        </p>
      )}

      <form className="panel" onSubmit={submit}>
        <div className="form-grid">
          <label>
            Brand
            <input value={form.brand} onChange={(e) => setField("brand", e.target.value)} required />
            {validationErrors.brand && <span className="field-error">{validationErrors.brand}</span>}
          </label>

          <label>
            Model
            <input value={form.model} onChange={(e) => setField("model", e.target.value)} required />
            {validationErrors.model && <span className="field-error">{validationErrors.model}</span>}
          </label>

          <label>
            Year
            <input
              type="number"
              value={form.year}
              min={1995}
              max={2026}
              onChange={(e) => setField("year", Number(e.target.value))}
              required
            />
            {validationErrors.year && <span className="field-error">{validationErrors.year}</span>}
          </label>

          <label>
            Kilometers Driven
            <input
              type="number"
              value={form.kilometersDriven}
              min={0}
              onChange={(e) => setField("kilometersDriven", Number(e.target.value))}
              required
            />
            {validationErrors.kilometersDriven && <span className="field-error">{validationErrors.kilometersDriven}</span>}
          </label>

          <label>
            Fuel Type
            <select value={form.fuelType} onChange={(e) => setField("fuelType", e.target.value)}>
              <option>Petrol</option>
              <option>Diesel</option>
              <option>CNG</option>
              <option>Electric</option>
            </select>
          </label>

          <label>
            Transmission
            <select value={form.transmission} onChange={(e) => setField("transmission", e.target.value)}>
              <option>Manual</option>
              <option>Automatic</option>
            </select>
          </label>

          <label>
            Owners
            <input
              type="number"
              value={form.owners}
              min={1}
              max={5}
              onChange={(e) => setField("owners", Number(e.target.value))}
              required
            />
            {validationErrors.owners && <span className="field-error">{validationErrors.owners}</span>}
          </label>

          <label>
            Location
            <input value={form.location ?? ""} onChange={(e) => setField("location", e.target.value)} />
          </label>
        </div>

        <div className="actions-row">
          <button type="submit" disabled={!canSubmit}>{loading ? "Predicting..." : "Predict Price"}</button>
          <button type="button" className="secondary" onClick={resetForm} disabled={loading}>Reset</button>
        </div>
      </form>

      {error && <p className="status-banner error">{error}</p>}

      {loading && (
        <section className="panel result skeleton">
          <h2>Calculating fair market value...</h2>
          <p>Please wait while we compare your car profile.</p>
        </section>
      )}

      {!loading && result && (
        <section className="panel result">
          <h2>Estimated Market Price: {formatINR(result.predictedPrice)}</h2>
          <p>Range: {formatINR(result.minPrice)} - {formatINR(result.maxPrice)}</p>
          <p>Confidence: {(result.confidence * 100).toFixed(1)}%</p>
          <p>Model Version: {result.modelVersion}</p>
          <p>{result.explanation}</p>
        </section>
      )}
    </div>
  );
}

export default App;
