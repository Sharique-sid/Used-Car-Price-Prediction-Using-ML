import { API_BASE_URL } from "./config";

export async function checkApiHealth() {
  try {
    const response = await fetch(`${API_BASE_URL}/api/health`, {
      method: "GET"
    });
    return response.ok;
  } catch {
    return false;
  }
}

export async function createPrediction(formPayload) {
  const response = await fetch(`${API_BASE_URL}/api/predictions`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(formPayload)
  });

  if (!response.ok) {
    throw new Error(`Prediction request failed: ${response.status}`);
  }

  return response.json();
}
