$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (-not $env:DB_PASSWORD) { $env:DB_PASSWORD = 'bg123' }
$env:CLUB_DEMO = 'true'
mvn spring-boot:run
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
