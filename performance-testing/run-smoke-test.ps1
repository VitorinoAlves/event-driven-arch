param(
    [string]$BaseUrl = "http://localhost:8081",
    [string]$RunPrefix = "smoke-$(Get-Date -Format 'yyyyMMdd-HHmmss')",
    [string]$PostgresContainer = "postgres",
    [string]$PostgresUser = "admin",
    [string]$PostgresDb = "app_db"
)

$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$seedSql = Join-Path $scriptDir "seed-products.sql"
$k6Script = Join-Path $scriptDir "script.js"

Write-Host "Seeding/replenishing 50 products in PostgreSQL ($PostgresContainer/$PostgresDb)..."
Get-Content -Raw -Path $seedSql | docker exec -i $PostgresContainer psql -v ON_ERROR_STOP=1 -U $PostgresUser -d $PostgresDb
if ($LASTEXITCODE -ne 0) {
    throw "Failed to seed/replenish products in PostgreSQL (exit code $LASTEXITCODE)."
}

Write-Host "Running k6 smoke test against $BaseUrl with RUN_PREFIX=$RunPrefix..."
Get-Content -Raw -Path $k6Script | docker run --rm -i `
    -e BASE_URL=$BaseUrl `
    -e RUN_PREFIX=$RunPrefix `
    grafana/k6 run -
exit $LASTEXITCODE
