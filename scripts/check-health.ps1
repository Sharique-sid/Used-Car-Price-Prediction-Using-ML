param(
    [int]$BackendPort = 8082,
    [int]$InferencePort = 8001
)

Write-Host "Checking services..."

try {
    $inference = Invoke-RestMethod -Uri "http://localhost:$InferencePort/health" -Method Get
    Write-Host "Inference health:" ($inference | ConvertTo-Json -Compress)
} catch {
    Write-Host "Inference health failed on port $InferencePort"
    exit 1
}

try {
    $backend = Invoke-RestMethod -Uri "http://localhost:$BackendPort/api/health" -Method Get
    Write-Host "Backend health:" ($backend | ConvertTo-Json -Compress)
} catch {
    Write-Host "Backend health failed on port $BackendPort"
    exit 1
}

$body = @{
    brand = "Maruti"
    model = "Swift"
    year = 2019
    kilometersDriven = 45000
    fuelType = "Petrol"
    transmission = "Manual"
    owners = 1
    location = "Bangalore"
} | ConvertTo-Json

try {
    $prediction = Invoke-RestMethod -Uri "http://localhost:$BackendPort/api/predictions" -Method Post -ContentType "application/json" -Body $body
    Write-Host "Prediction sample:" ($prediction | ConvertTo-Json -Compress)
} catch {
    Write-Host "Prediction call failed on backend port $BackendPort"
    exit 1
}

Write-Host "All health checks passed."
