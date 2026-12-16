$ErrorActionPreference = "Stop"

$root = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
Set-Location $root

Write-Host "Levantando infraestructura Docker (ActiveMQ, Consul, Nginx)..." -ForegroundColor Cyan
docker compose -f (Join-Path $PSScriptRoot "compose.yaml") up -d

Write-Host "Esperando a que ActiveMQ (61616) este listo..." -ForegroundColor Cyan
for ($i = 0; $i -lt 30; $i++) {
    $tcp = Test-NetConnection -ComputerName "localhost" -Port 61616 -InformationLevel Quiet -WarningAction SilentlyContinue
    if ($tcp) { break }
    Start-Sleep -Seconds 1
}

if (Test-Path "C:\Users\adri0\.jdks\openjdk-27") {
    $env:JAVA_HOME = "C:\Users\adri0\.jdks\openjdk-27"
}
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\java.exe" } else { "java" }

$mvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
if (-not (Test-Path $mvn)) {
    $mvn = "mvn"
}

Write-Host "Compilando modulos y preparando classpaths..." -ForegroundColor Cyan
& $mvn -q compile dependency:build-classpath "-Dmdep.outputFile=target/cp.txt"

function Start-Microservice($svc) {
    Write-Host "Arrancando $svc..." -ForegroundColor Green
    $classes = Join-Path $root "$svc\target\classes"
    $cpFile = Join-Path $root "$svc\target\cp.txt"
    $deps = (Get-Content $cpFile -Raw).Trim()
    $classpath = "$classes;$deps"
    $cmd = "Set-Location '$root'; & '$java' -Xmx128m -cp '$classpath' software.ulpgc.controlpresencia.Main"
    Start-Process powershell -WindowStyle Minimized -ArgumentList "-NoExit", "-Command", $cmd
}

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
    Start-Microservice $svc
}

Write-Host "Esperando a que se inicialicen las bases de datos SQLite..." -ForegroundColor Cyan
Start-Sleep -Seconds 4

foreach ($svc in $services) {
    Start-Microservice $svc
}

Write-Host "Todos los servicios lanzados (10 JVMs con -Xmx128m). Revisa http://localhost:8500 (Consul)." -ForegroundColor Yellow
