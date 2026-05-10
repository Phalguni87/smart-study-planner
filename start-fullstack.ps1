$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$backend = Join-Path $root "backend"
$frontend = Join-Path $root "frontend"

Write-Host "Starting Smart Study Planner full stack..." -ForegroundColor Cyan
Write-Host "Backend:  http://localhost:8080/api" -ForegroundColor DarkCyan
Write-Host "Frontend: http://localhost:5173" -ForegroundColor DarkCyan
Write-Host ""

$backendEnv = @{
  "SPRING_PROFILES_ACTIVE" = "demo"
  "JWT_SECRET" = "change-this-development-secret-change-this-development-secret"
  "CORS_ALLOWED_ORIGINS" = "http://localhost:5173,http://127.0.0.1:5173"
}

$backendEnv.GetEnumerator() | ForEach-Object {
  [Environment]::SetEnvironmentVariable($_.Key, $_.Value, "Process")
}

Start-Process -FilePath "mvn.cmd" -ArgumentList "spring-boot:run" -WorkingDirectory $backend -WindowStyle Hidden
Start-Sleep -Seconds 8
Start-Process -FilePath "npm.cmd" -ArgumentList "run","dev","--","--host","127.0.0.1" -WorkingDirectory $frontend -WindowStyle Hidden

Write-Host "Started. Open http://localhost:5173" -ForegroundColor Green
Write-Host "Demo login: demo@smartstudy.dev / password" -ForegroundColor Green
