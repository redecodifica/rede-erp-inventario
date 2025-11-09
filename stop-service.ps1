# Script para detener Inventario Service
Write-Host "Deteniendo Inventario Service..." -ForegroundColor Cyan

# Buscar el proceso Java del inventario-service
$processes = Get-WmiObject Win32_Process | Where-Object {
    $_.CommandLine -like "*inventario-service*" -and $_.Name -eq "java.exe"
}

if ($processes) {
    foreach ($proc in $processes) {
        Write-Host "Deteniendo proceso PID: $($proc.ProcessId)" -ForegroundColor Yellow
        Stop-Process -Id $proc.ProcessId -Force
    }
    Start-Sleep -Seconds 2
    Write-Host "Inventario Service DETENIDO" -ForegroundColor Green
} else {
    Write-Host "No se encontro ningun proceso de Inventario Service corriendo" -ForegroundColor Yellow
}

# Limpiar jobs de PowerShell
$jobs = Get-Job | Where-Object { $_.Command -like "*mvn spring-boot:run*" }
if ($jobs) {
    Remove-Job -Job $jobs -Force
    Write-Host "Jobs de PowerShell limpiados" -ForegroundColor Gray
}
