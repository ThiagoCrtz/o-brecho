$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$config = Join-Path $PSScriptRoot '.env'
if (-not (Test-Path -LiteralPath $config)) {
  $dbSecret = [guid]::NewGuid().ToString('N')
  $adminSecret = 'ANG-' + [guid]::NewGuid().ToString('N').Substring(0,16)
  @("DB_PASSWORD=$dbSecret", "BOOTSTRAP_USERNAME=administrador", "BOOTSTRAP_PASSWORD=$adminSecret") | Set-Content -LiteralPath $config -Encoding UTF8
  Write-Host 'Credenciais iniciais criadas no arquivo .env. Guarde esse arquivo; não publique.'
}
Get-Content -LiteralPath $config | ForEach-Object {
  if ($_ -match '^([A-Z_]+)=(.*)$') { [Environment]::SetEnvironmentVariable($matches[1],$matches[2],'Process') }
}
docker compose -p o-brecho -f compose.apresentacao.yml up -d --wait
if ($LASTEXITCODE -ne 0) { throw 'Não foi possível iniciar o PostgreSQL. Abra o Docker Desktop e tente novamente.' }
$env:DB_URL='jdbc:postgresql://127.0.0.1:55432/brecho'
$env:DB_USER='brecho'
$env:FRONTEND_ORIGIN='http://localhost:8080'
Push-Location frontend
try {
  npm ci
  if ($LASTEXITCODE -ne 0) { throw 'Falha na instalação do frontend.' }
  npm run build
  if ($LASTEXITCODE -ne 0) { throw 'Falha no build do frontend.' }
} finally { Pop-Location }
$static = Join-Path $PSScriptRoot 'backend/src/main/resources/static'
New-Item -ItemType Directory -Force -Path $static | Out-Null
Copy-Item -Path 'frontend/dist/*' -Destination $static -Recurse -Force
Push-Location backend
try {
  mvn verify
  if ($LASTEXITCODE -ne 0) { throw 'Os testes não passaram. A inicialização foi interrompida.' }
  Write-Host 'Abra http://localhost:8080. Para encerrar a aplicação, use Ctrl+C. O banco permanece salvo.'
  java -jar target/brecho-api-1.0.0-SNAPSHOT.jar
} finally { Pop-Location }
