<#
.SYNOPSIS
    Detiene todos los procesos de microservicios de Forte & Piano registrados en logs\pids.json
    y libera los puertos 8080-8084 y 8761 en caso de procesos huerfanos.
#>
$root = Split-Path -Parent $PSScriptRoot
$pidsFile = Join-Path $root "logs\pids.json"
$detenidos = @{}

if (Test-Path $pidsFile) {
    $entries = Get-Content $pidsFile -Raw | ConvertFrom-Json
    if ($entries -isnot [System.Array]) { $entries = @($entries) }
    foreach ($entry in $entries) {
        $proc = Get-Process -Id $entry.Pid -ErrorAction SilentlyContinue
        if ($proc) {
            Stop-Process -Id $entry.Pid -Force -ErrorAction SilentlyContinue
            $detenidos[$entry.Pid] = $true
            Write-Host "[DETENIDO] $($entry.Nombre) (PID $($entry.Pid), puerto $($entry.Puerto))" -ForegroundColor Yellow
        }
    }
    Remove-Item $pidsFile -Force -ErrorAction SilentlyContinue
}

foreach ($port in @(8080, 8081, 8082, 8083, 8084, 8761)) {
    $conns = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    foreach ($c in $conns) {
        if ($c.OwningProcess -gt 0 -and -not $detenidos.ContainsKey($c.OwningProcess)) {
            Stop-Process -Id $c.OwningProcess -Force -ErrorAction SilentlyContinue
            $detenidos[$c.OwningProcess] = $true
            Write-Host "[DETENIDO] Proceso PID $($c.OwningProcess) en puerto $port" -ForegroundColor Yellow
        }
    }
}

if ($detenidos.Count -eq 0) {
    Write-Host "[OK] No habia microservicios activos." -ForegroundColor DarkGray
}
