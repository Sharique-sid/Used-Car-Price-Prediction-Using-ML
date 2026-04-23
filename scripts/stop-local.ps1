$pidsFile = Join-Path (Join-Path $PSScriptRoot ".runtime") "local-pids.json"

if (!(Test-Path $pidsFile)) {
    Write-Host "No local PID file found at $pidsFile"
    exit 0
}

$pids = Get-Content $pidsFile -Raw | ConvertFrom-Json

foreach ($name in @("frontend", "backend", "inference")) {
    $processId = $pids.$name
    if ($null -ne $processId) {
        try {
            Stop-Process -Id $processId -Force -ErrorAction Stop
            Write-Host "Stopped $name (PID: $processId)"
        } catch {
            Write-Host "Could not stop $name (PID: $processId). It may already be stopped."
        }
    }
}

Remove-Item $pidsFile -ErrorAction SilentlyContinue
Write-Host "Local stack stop routine finished."
