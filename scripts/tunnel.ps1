# Tunnel script for exposing local backend to internet (ePayco webhooks)
# Requires: Node.js (for localtunnel)
#
# Usage:
#   .\scripts\tunnel.ps1                    # random subdomain
#   .\scripts\tunnel.ps1 -Subdomain reservas  # custom subdomain
#   .\scripts\tunnel.ps1 -Port 8080          # custom port

param(
  [string]$Subdomain = "",
  [int]$Port = 8080
)

# Check if localtunnel is available
$lt = Get-Command lt -ErrorAction SilentlyContinue
if (-not $lt) {
  Write-Host "Installing localtunnel..." -ForegroundColor Yellow
  npm install -g localtunnel
  if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Could not install localtunnel. Try: npm install -g localtunnel" -ForegroundColor Red
    exit 1
  }
}

$subArg = if ($Subdomain) { "--subdomain $Subdomain" } else { "" }

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "  Start your backend first:" -ForegroundColor Yellow
Write-Host "  cd backend && mvn spring-boot:run" -ForegroundColor Yellow
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Starting tunnel on http://localhost:$Port ..." -ForegroundColor Green
Write-Host ""

# Start the tunnel
$env:APP_BASE_URL = "https://$Subdomain.loca.lt"
if ($Subdomain) {
  lt --port $Port --subdomain $Subdomain
} else {
  lt --port $Port
}
