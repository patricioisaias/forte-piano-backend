<#
.SYNOPSIS
    Levanta toda la arquitectura de microservicios de Forte & Piano en orden:
    1. eureka-server (:8761)
    2. ms-usuarios (:8081), ms-catalogo (:8082), ms-ventas (:8083), ms-contenido (:8084)
    3. api-gateway (:8080)
#>
param(
    [switch]$Rebuild
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

# Cargar variables de entorno desde .env si existe
$envFile = Join-Path $root ".env"
if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        $line = $_.Trim()
        if ($line -and -not $line.StartsWith("#") -and $line -match "^([^=]+)=(.*)$") {
            $key = $matches[1].Trim()
            $val = $matches[2].Trim().Trim('"').Trim("'")
            if (-not [Environment]::GetEnvironmentVariable($key)) {
                [Environment]::SetEnvironmentVariable($key, $val, "Process")
            }
        }
    }
}

if (-not $env:JWT_SECRET -or $env:JWT_SECRET.Length -lt 32) {
    Write-Error "Falta JWT_SECRET (minimo 32 caracteres). Copia .env.example a .env y define una clave generada con 'openssl rand -base64 32'."
    exit 1
}

$logsDir = Join-Path $root "logs"
if (!(Test-Path $logsDir)) { New-Item -ItemType Directory -Path $logsDir -Force | Out-Null }

# Detener instancias previas para evitar bloqueos de archivos .jar en Windows y conflictos de puertos
Write-Host "Verificando y deteniendo instancias previas de microservicios..." -ForegroundColor DarkCyan
& (Join-Path $PSScriptRoot "stop-microservices.ps1")
Start-Sleep -Seconds 2

$servicios = @(
    @{ Nombre = "eureka-server"; Puerto = 8761; Jar = "eureka-server\target\eureka-server-2.0.0-SNAPSHOT.jar" },
    @{ Nombre = "ms-usuarios";   Puerto = 8081; Jar = "ms-usuarios\target\ms-usuarios-2.0.0-SNAPSHOT.jar" },
    @{ Nombre = "ms-catalogo";   Puerto = 8082; Jar = "ms-catalogo\target\ms-catalogo-2.0.0-SNAPSHOT.jar" },
    @{ Nombre = "ms-ventas";     Puerto = 8083; Jar = "ms-ventas\target\ms-ventas-2.0.0-SNAPSHOT.jar" },
    @{ Nombre = "ms-contenido";  Puerto = 8084; Jar = "ms-contenido\target\ms-contenido-2.0.0-SNAPSHOT.jar" },
    @{ Nombre = "api-gateway";   Puerto = 8080; Jar = "api-gateway\target\api-gateway-2.0.0-SNAPSHOT.jar" }
)

$faltaJar = $false
foreach ($s in $servicios) {
    if (!(Test-Path (Join-Path $root $s.Jar))) { $faltaJar = $true; break }
}

if ($Rebuild -or $faltaJar) {
    Write-Host "Compilando y empaquetando todos los modulos Maven..." -ForegroundColor Cyan
    & .\mvnw.cmd package -DskipTests
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Fallo la compilacion Maven."
        exit 1
    }
}

function Wait-Port($puerto, $nombre, $timeoutSec = 45) {
    $elapsed = 0
    while ($elapsed -lt $timeoutSec) {
        try {
            $tcp = New-Object System.Net.Sockets.TcpClient
            $tcp.Connect("127.0.0.1", $puerto)
            $tcp.Close()
            Write-Host "  [OK] $nombre escuchando en puerto $puerto" -ForegroundColor Green
            return $true
        } catch {
            Start-Sleep -Seconds 1
            $elapsed++
        }
    }
    Write-Warning "  [TIMEOUT] $nombre no respondio en el puerto $puerto tras ${timeoutSec}s. Revisa logs\$nombre.err.log"
    return $false
}

$pids = @()

function Start-Microservice($svc) {
    $jarPath = Join-Path $root $svc.Jar
    $outLog = Join-Path $logsDir "$($svc.Nombre).out.log"
    $errLog = Join-Path $logsDir "$($svc.Nombre).err.log"

    Write-Host "Iniciando $($svc.Nombre) en puerto $($svc.Puerto)..." -ForegroundColor Yellow
    $proc = Start-Process -FilePath "java" `
        -ArgumentList "-jar", "`"$jarPath`"" `
        -WorkingDirectory $root `
        -RedirectStandardOutput $outLog `
        -RedirectStandardError $errLog `
        -PassThru `
        -WindowStyle Hidden

    return @{ Nombre = $svc.Nombre; Puerto = $svc.Puerto; Pid = $proc.Id }
}

# 1. Levantar Eureka Server primero
$eurekaInfo = Start-Microservice $servicios[0]
$pids += $eurekaInfo
Wait-Port 8761 "eureka-server" 45 | Out-Null

# 2. Levantar microservicios de dominio + API Gateway
for ($i = 1; $i -lt $servicios.Count; $i++) {
    $pids += Start-Microservice $servicios[$i]
}

$pids | ConvertTo-Json | Set-Content (Join-Path $logsDir "pids.json") -Encoding UTF8

Write-Host "`nEsperando a que los microservicios y el API Gateway esten listos..." -ForegroundColor Cyan
for ($i = 1; $i -lt $servicios.Count; $i++) {
    Wait-Port $servicios[$i].Puerto $servicios[$i].Nombre 60 | Out-Null
}

Write-Host "`n================================================================" -ForegroundColor Green
Write-Host " Forte & Piano Microservicios INICIADOS" -ForegroundColor Green
Write-Host "  - Eureka Dashboard : http://localhost:8761"
Write-Host "  - API Gateway      : http://localhost:8080/api/v1"
Write-Host "  - Swagger UI (All) : http://localhost:8080/swagger-ui.html"
Write-Host "  - ms-usuarios      : http://localhost:8081"
Write-Host "  - ms-catalogo      : http://localhost:8082"
Write-Host "  - ms-ventas        : http://localhost:8083"
Write-Host "  - ms-contenido     : http://localhost:8084"
Write-Host "  - Logs             : $logsDir"
Write-Host "  - Detener todo     : .\scripts\stop-microservices.ps1"
Write-Host "================================================================" -ForegroundColor Green
