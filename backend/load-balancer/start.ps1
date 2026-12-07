$ErrorActionPreference = "Stop"

$root = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
Set-Location $root

$mvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
if (-not (Test-Path $mvn)) {
    $mvn = "mvn"
}

Write-Host "Compilando modulos..." -ForegroundColor Cyan
& $mvn -q compile

$adminServices = @(
    "backend/employee-admin",
    "backend/building-admin",
    "backend/schedule-admin",
    "backend/auth-service"
)

$services = @(
    "backend/tracking-service",
    "backend/storer",
    "backend/employee-service",
    "backend/building-service",
    "backend/schedule-service",
    "backend/reporting-service"
)

foreach ($svc in $adminServices) {
    Write-Host "Arrancando $svc..." -ForegroundColor Green
    $cmd = "Set-Location '$root'; `$env:JAVA_HOME='C:\Users\adri0\.jdks\openjdk-27'; & '$mvn' -pl $svc exec:java '-Dexec.mainClass=software.ulpgc.controlpresencia.Main'"
    Start-Process powershell -WindowStyle Minimized -ArgumentList "-NoExit", "-Command", $cmd
}

Write-Host "Esperando a que se inicialicen las bases de datos SQLite..." -ForegroundColor Cyan
Start-Sleep -Seconds 4

foreach ($svc in $services) {
    Write-Host "Arrancando $svc..." -ForegroundColor Green
    $cmd = "Set-Location '$root'; `$env:JAVA_HOME='C:\Users\adri0\.jdks\openjdk-27'; & '$mvn' -pl $svc exec:java '-Dexec.mainClass=software.ulpgc.controlpresencia.Main'"
    Start-Process powershell -WindowStyle Minimized -ArgumentList "-NoExit", "-Command", $cmd
}

Write-Host "Todos los servicios lanzados. Revisa http://localhost:8500 (Consul)." -ForegroundColor Yellow
