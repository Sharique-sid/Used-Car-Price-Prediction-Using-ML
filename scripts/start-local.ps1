param(
    [int]$FrontendPort = 5173,
    [int]$BackendPort = 8082,
    [int]$InferencePort = 8001
)

$root = Split-Path -Parent $PSScriptRoot
$runtimeDir = Join-Path $PSScriptRoot ".runtime"
$pidsFile = Join-Path $runtimeDir "local-pids.json"
$frontendEnvFile = Join-Path $root "frontend\.env"

if (!(Test-Path $runtimeDir)) {
    New-Item -Path $runtimeDir -ItemType Directory | Out-Null
}

Set-Content -Path $frontendEnvFile -Value "VITE_API_BASE_URL=http://localhost:$BackendPort"

$inferenceCmd = "Set-Location '$root\inference-service'; c:/python313/python.exe -m uvicorn app:app --host 0.0.0.0 --port $InferencePort"
$backendCmd = "mvn -q -f '$root\backend\pom.xml' '-Dspring-boot.run.arguments=--server.port=$BackendPort' spring-boot:run"
$frontendCmd = "Set-Location '$root\frontend'; npm run dev"

$inferenceProc = Start-Process -FilePath powershell -ArgumentList @("-NoExit", "-Command", $inferenceCmd) -PassThru
$backendProc = Start-Process -FilePath powershell -ArgumentList @("-NoExit", "-Command", $backendCmd) -PassThru
$frontendProc = Start-Process -FilePath powershell -ArgumentList @("-NoExit", "-Command", $frontendCmd) -PassThru

$pids = [ordered]@{
    inference = $inferenceProc.Id
    backend = $backendProc.Id
    frontend = $frontendProc.Id
    startedAt = (Get-Date).ToString("s")
    ports = [ordered]@{
        frontend = $FrontendPort
        backend = $BackendPort
        inference = $InferencePort
    }
}

$pids | ConvertTo-Json | Set-Content -Path $pidsFile

Write-Host "Local stack started."
Write-Host "Frontend: http://localhost:$FrontendPort"
Write-Host "Backend:  http://localhost:$BackendPort"
Write-Host "Inference: http://localhost:$InferencePort"
Write-Host "PID file: $pidsFile"
