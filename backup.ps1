param([switch]$TestarRestauracao)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force -Path backups | Out-Null
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$file = "backups/brecho-$stamp.dump"
docker compose -p o-brecho -f compose.apresentacao.yml exec -T banco pg_dump -U brecho -d brecho -Fc -f /tmp/brecho-backup.dump
if ($LASTEXITCODE -ne 0) { throw 'Falha ao gerar backup.' }
docker compose -p o-brecho -f compose.apresentacao.yml cp banco:/tmp/brecho-backup.dump $file
if ($LASTEXITCODE -ne 0) { throw 'Falha ao copiar backup.' }
Write-Host "Backup salvo em $file"
if ($TestarRestauracao) {
  $restoreDb = 'restauracao_' + (Get-Date -Format 'yyyyMMddHHmmss')
  docker compose -p o-brecho -f compose.apresentacao.yml exec -T banco createdb -U brecho $restoreDb
  if ($LASTEXITCODE -ne 0) { throw 'Falha ao criar banco isolado.' }
  docker compose -p o-brecho -f compose.apresentacao.yml exec -T banco pg_restore -U brecho -d $restoreDb --exit-on-error /tmp/brecho-backup.dump
  if ($LASTEXITCODE -ne 0) { throw 'Falha na restauracao.' }
  $query = "SELECT count(*)::text || ':' || coalesce(sum(total),0)::text FROM sale; SELECT count(*)::text || ':' || coalesce(sum(amount),0)::text FROM payment; SELECT count(*) FROM customer; SELECT count(*) FROM product;"
  $original = docker compose -p o-brecho -f compose.apresentacao.yml exec -T banco psql -U brecho -d brecho -t -A -c $query
  if ($LASTEXITCODE -ne 0) { throw 'Falha na consulta original.' }
  $restored = docker compose -p o-brecho -f compose.apresentacao.yml exec -T banco psql -U brecho -d $restoreDb -t -A -c $query
  if ($LASTEXITCODE -ne 0 -or ($original -join '|') -ne ($restored -join '|')) { throw 'Totais restaurados divergentes.' }
  Write-Host "Restauracao verificada em $restoreDb. Banco original preservado."
  "Data: $stamp", "Banco isolado: $restoreDb", "Comparacao: OK", ($restored -join ' | ') | Set-Content "backups/verificacao-$stamp.txt"
}
