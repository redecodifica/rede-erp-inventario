# Script para iniciar Inventario Service en background
Write-Host "Iniciando Inventario Service en background..." -ForegroundColor Cyan

# Navegar al directorio del servicio
Set-Location $PSScriptRoot

# Verificar si ya está corriendo
$existing = Get-WmiObject Win32_Process | Where-Object {
    $_.CommandLine -like "*inventario-service*" -and $_.Name -eq "java.exe"
}

if ($existing) {
    Write-Host "Inventario Service ya esta corriendo (PID: $($existing.ProcessId))" -ForegroundColor Yellow
    Write-Host "Usa stop-service.ps1 para detenerlo primero" -ForegroundColor Yellow
    exit 1
}

# Iniciar Maven en una nueva ventana oculta
$psi = New-Object System.Diagnostics.ProcessStartInfo
$psi.FileName = "powershell.exe"
$psi.Arguments = "-NoProfile -Command `"cd '$PSScriptRoot'; mvn spring-boot:run`""
$psi.WindowStyle = "Hidden"
$psi.CreateNoWindow = $true

$process = [System.Diagnostics.Process]::Start($psi)

Write-Host "Esperando que el servicio inicie (15 segundos)..." -ForegroundColor Yellow
Start-Sleep -Seconds 15

# Verificar si el puerto está escuchando
$port = netstat -ano | Select-String ":8083.*LISTENING"
if ($port) {
    Write-Host "Inventario Service INICIADO correctamente" -ForegroundColor Green
    Write-Host "URL: http://localhost:8083/api/inventario" -ForegroundColor Cyan
    Write-Host "Swagger: http://localhost:8083/swagger-ui.html" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Para detener: .\stop-service.ps1" -ForegroundColor Gray
} else {
    Write-Host "Error: El servicio no pudo iniciar en el puerto 8083" -ForegroundColor Red
    Write-Host "Verifica los logs manualmente" -ForegroundColor Yellow
    exit 1
}
