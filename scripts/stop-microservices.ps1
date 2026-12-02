<#
.SYNOPSIS
    Detiene todos los procesos de microservicios de Forte & Piano registrados en logs\pids.json.
#>
$root = Split-Path -Parent $PSScriptRoot
$pidsFile = Join-Path $root "logs\pids.json"

if (Test-Path $pidsFile) {
    $entries = Get-Content $pidsFile -Raw | ConvertFrom-Json
    if ($entries -isnot [System.Array]) { $entries = @($entries) }
    foreach ($entry in $entries) {
        $proc = Get-Process -Id $entry.Pid -ErrorAction SilentlyContinue
        if ($proc) {
            Stop-Process -Id $entry.Pid -Force -ErrorAction SilentlyContinue
            Write-Host "[DETENIDO] $($entry.Nombre) (PID $($entry.Pid), puerto $($entry.Puerto))" -ForegroundColor Yellow
        } else {
            Write-Host "[YA INACTIVO] $($entry.Nombre) (PID $($entry.Pid))" -ForegroundColor DarkGray
        }
    }
    Remove-Item $pidsFile -Force -ErrorAction SilentlyContinue
} else {
    Write-Host "No se encontro logs\pids.json. Buscando procesos en puertos 8080-8084 y 8761..." -ForegroundColor Cyan
    foreach ($port in @(8080, 8081, 8082, 8083, 8084, 8761)) {
        $conns = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
        foreach ($c in $conns) {
            Stop-Process -Id $c.OwningProcess -Force -ErrorAction SilentlyContinue
            Write-Host "[DETENIDO] Proceso PID $($c.OwningProcess) en puerto $port" -ForegroundColor Yellow
        }
    }
}
