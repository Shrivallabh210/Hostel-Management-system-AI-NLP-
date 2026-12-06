# Loads KEY=VALUE pairs from ..\.env into this PowerShell session, then starts Spring Boot.
$envFile = Join-Path $PSScriptRoot ".env"
if (-not (Test-Path $envFile)) { Write-Error "Create .env from .env.example first"; exit 1 }
Get-Content $envFile | Where-Object { $_ -match '^\s*[^#=\s]+=' } | ForEach-Object {
  $k, $v = $_ -split '=', 2
  Set-Item -Path "Env:$($k.Trim())" -Value $v.Trim()
}
Set-Location (Join-Path $PSScriptRoot "backend")
if (Test-Path ".\mvnw.cmd") { .\mvnw.cmd spring-boot:run } else { mvn spring-boot:run }
