# Smoke test do backend O Brecho (Spring Boot + JPA + H2).
# Uso: powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1
# Requer o backend em execucao em http://localhost:8081 (ajuste com -BaseUrl).

param(
    [string]$BaseUrl = "http://localhost:8081",
    [string]$Usuario = "admin",
    [string]$Senha = "Admin@12345"
)

$ErrorActionPreference = "Stop"
$script:session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$script:headers = @{}
$script:ok = 0

function Assert-Equal($actual, $expected, $label) {
    if ("$actual" -ne "$expected") {
        throw "FALHOU: $label (esperado '$expected', obtido '$actual')"
    }
    $script:ok++
    Write-Host "  OK  $label" -ForegroundColor Green
}

function Assert-True($condition, $label) {
    if (-not $condition) { throw "FALHOU: $label" }
    $script:ok++
    Write-Host "  OK  $label" -ForegroundColor Green
}

function Get-Csrf {
    $token = Invoke-RestMethod -Uri "$BaseUrl/api/auth/csrf" -Method Get -WebSession $script:session
    $script:headers = @{}
    $script:headers[$token.headerName] = $token.token
    return $token
}

function Invoke-Api($method, $path, $body = $null) {
    $params = @{
        Uri = "$BaseUrl$path"
        Method = $method
        WebSession = $script:session
        Headers = $script:headers
        UseBasicParsing = $true
    }
    if ($null -ne $body) {
        $params.ContentType = "application/json"
        $params.Body = ($body | ConvertTo-Json -Depth 12 -Compress)
    }
    return Invoke-RestMethod @params
}

# Retorna o status HTTP mesmo em 4xx/5xx (o Invoke-WebRequest lanca excecao).
function Get-Status($method, $path, $body = $null) {
    try {
        $params = @{
            Uri = "$BaseUrl$path"
            Method = $method
            WebSession = $script:session
            Headers = $script:headers
            UseBasicParsing = $true
        }
        if ($null -ne $body) {
            $params.ContentType = "application/json"
            $params.Body = ($body | ConvertTo-Json -Depth 12 -Compress)
        }
        $response = Invoke-WebRequest @params
        return [int]$response.StatusCode
    } catch {
        if ($_.Exception.Response) {
            return [int]$_.Exception.Response.StatusCode
        }
        throw
    }
}

function Get-ErrorBody($method, $path, $body = $null) {
    try {
        $params = @{
            Uri = "$BaseUrl$path"
            Method = $method
            WebSession = $script:session
            Headers = $script:headers
        }
        if ($null -ne $body) {
            $params.ContentType = "application/json"
            $params.Body = ($body | ConvertTo-Json -Depth 12 -Compress)
        }
        Invoke-RestMethod @params | Out-Null
        throw "Era esperado erro, mas a chamada retornou sucesso: $method $path"
    } catch {
        if ($_.ErrorDetails -and $_.ErrorDetails.Message) {
            return ($_.ErrorDetails.Message | ConvertFrom-Json)
        }
        if ($_.Exception.Response -and $_.Exception.Response.GetResponseStream) {
            $stream = $_.Exception.Response.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($stream)
            $text = $reader.ReadToEnd()
            $reader.Close()
            if ($text) { return ($text | ConvertFrom-Json) }
        }
        throw
    }
}

Write-Host "`n=== O Brecho - smoke test ($BaseUrl) ===`n" -ForegroundColor Cyan

# Disponibilidade e frontend
$health = Invoke-RestMethod -Uri "$BaseUrl/health" -Method Get
Assert-Equal $health.status "UP" "GET /health responde UP"
$homePage = Invoke-WebRequest -Uri "$BaseUrl/" -UseBasicParsing
Assert-Equal $homePage.StatusCode 200 "frontend servido em /"
Assert-Equal (Get-Status Get "/api/clientes") 401 "API protegida sem login"

# Login e CSRF
Get-Csrf | Out-Null
$loginErrado = $null
try {
    Invoke-WebRequest -Uri "$BaseUrl/api/auth/login" -Method Post -WebSession $script:session `
        -Headers $script:headers -UseBasicParsing `
        -ContentType "application/x-www-form-urlencoded" `
        -Body @{ username = $Usuario; password = "senha-errada" } | Out-Null
} catch { $loginErrado = [int]$_.Exception.Response.StatusCode }
Assert-Equal $loginErrado 401 "login com senha errada retorna 401"

$login = Invoke-WebRequest -Uri "$BaseUrl/api/auth/login" -Method Post -WebSession $script:session `
    -Headers $script:headers -UseBasicParsing `
    -ContentType "application/x-www-form-urlencoded" `
    -Body @{ username = $Usuario; password = $Senha }
Assert-Equal $login.StatusCode 204 "login valido retorna 204"
Get-Csrf | Out-Null
$me = Invoke-Api Get "/api/auth/me"
Assert-Equal $me.usuario $Usuario "sessao autenticada em /api/auth/me"

# CRUD de funcionario (entidade relacionada a doacao e venda)
$equipe = Invoke-Api Get "/api/equipe"
Assert-True ($equipe.Count -ge 3) "seed criou ao menos 3 funcionarios"
$admin = $equipe | Where-Object { $_.perfil -eq "ADMINISTRADOR" } | Select-Object -First 1
Assert-True ($null -ne $admin) "seed possui administrador"

$novoFuncionario = Invoke-Api Post "/api/equipe" @{
    nome = "Atendente Smoke"; perfil = "ATENDENTE"; ativo = $true
}
Assert-Equal $novoFuncionario.perfil "ATENDENTE" "POST /api/equipe cria funcionario"
$editado = Invoke-Api Put "/api/equipe/$($novoFuncionario.id)" @{
    nome = "Triagem Smoke"; perfil = "TRIAGEM"
}
Assert-Equal $editado.nome "Triagem Smoke" "PUT /api/equipe atualiza funcionario"
Assert-Equal (Get-Status Delete "/api/equipe/$($novoFuncionario.id)") 204 "DELETE /api/equipe arquiva funcionario"
Assert-Equal (Invoke-Api Get "/api/equipe/$($novoFuncionario.id)").ativo $false "funcionario arquivado fica inativo"
Assert-Equal (Get-Status Delete "/api/equipe/$($admin.id)") 409 "nao permite arquivar o ultimo administrador ativo"

# CRUD de categoria + validacao
$sufixo = [guid]::NewGuid().ToString("N").Substring(0, 8)
$categoria = Invoke-Api Post "/api/categorias" @{ nome = "Smoke $sufixo"; descricao = "Teste" }
Assert-True ($null -ne $categoria.id) "POST /api/categorias cria categoria"
$categoriaEditada = Invoke-Api Put "/api/categorias/$($categoria.id)" @{
    nome = "Smoke editada $sufixo"; descricao = "Atualizada"
}
Assert-Equal $categoriaEditada.nome "Smoke editada $sufixo" "PUT /api/categorias atualiza categoria"
$erroValidacao = Get-ErrorBody Post "/api/categorias" @{ nome = ""; descricao = "" }
Assert-Equal $erroValidacao.erros.nome "Informe o nome da categoria." "validacao devolve mensagem por campo"

# Cliente e doacao (relacionamentos Funcionario 1:N Doacao 1:N Produto)
$telefone = "159" + (Get-Random -Minimum 10000000 -Maximum 99999999)
$cliente = Invoke-Api Post "/api/clientes" @{
    nome = "Cliente Smoke"; telefone = $telefone; email = "smoke-$sufixo@example.test"; observacoes = ""
}
Assert-Equal $cliente.ativo $true "POST /api/clientes cria cliente"

$doacao = Invoke-Api Post "/api/doacoes" @{
    origem = "Smoke $sufixo"; observacoes = "Teste"; recebidaPorId = $admin.id
    produtos = @(
        @{ nome = "Blusa Smoke"; descricao = "Algodao"; tamanho = "M"; marca = "Sem marca"; condicao = "BOM"; observacoes = "" }
    )
}
$peca = $doacao.produtos[0]
Assert-Equal $peca.doacaoId $doacao.id "peca retorna a FK da doacao"
Assert-Equal $peca.status "PENDENTE" "peca nasce PENDENTE"
$pecasDoacao = Invoke-Api Get "/api/doacoes/$($doacao.id)/produtos"
Assert-Equal $pecasDoacao[0].id $peca.id "GET /api/doacoes/{id}/produtos navega a relacao"

# Regra: peca pendente nao pode ser vendida
$vendaPendente = @{ clienteId = $cliente.id; funcionarioId = $admin.id; produtoIds = @($peca.id); metodo = "PIX" }
Assert-Equal (Get-Status Post "/api/vendas" $vendaPendente) 409 "peca pendente nao pode ser vendida"

# Triagem e venda com pagamento (transacao unica)
$aprovada = Invoke-Api Post "/api/triagens/$($peca.id)/aprovar" @{
    categoriaId = $categoria.id; preco = 35.5; localizacao = "Arara Smoke"
}
Assert-Equal $aprovada.status "DISPONIVEL" "triagem aprova e precifica a peca"
$porCategoria = Invoke-Api Get "/api/categorias/$($categoria.id)/produtos"
Assert-True (@($porCategoria | Where-Object { $_.id -eq $peca.id }).Count -eq 1) "GET /api/categorias/{id}/produtos navega a relacao"

$venda = Invoke-Api Post "/api/vendas" $vendaPendente
Assert-Equal ([math]::Round([double]$venda.total, 2)) 35.5 "venda calcula o total no servidor"
Assert-Equal $venda.itens[0].produtoId $peca.id "venda contem o item da peca"
Assert-Equal ([math]::Round([double]$venda.pagamento.valor, 2)) 35.5 "pagamento criado na mesma transacao"
$detalhe = Invoke-Api Get "/api/vendas/$($venda.id)"
Assert-Equal $detalhe.pagamento.metodo "PIX" "GET /api/vendas/{id} devolve item e pagamento"
$historico = Invoke-Api Get "/api/clientes/$($cliente.id)/vendas"
Assert-True (@($historico | Where-Object { $_.id -eq $venda.id }).Count -eq 1) "GET /api/clientes/{id}/vendas devolve historico"
Assert-Equal (Invoke-Api Get "/api/produtos/$($peca.id)").status "VENDIDO" "venda baixa o estoque"
Assert-Equal (Get-Status Post "/api/vendas" $vendaPendente) 409 "venda repetida e bloqueada"

# Integridade referencial e exclusao logica
Assert-Equal (Get-Status Delete "/api/categorias/$($categoria.id)") 409 "categoria com peca vinculada nao pode ser excluida"
Assert-Equal (Get-Status Delete "/api/doacoes/$($doacao.id)") 409 "doacao com peca nao pode ser excluida"
Assert-Equal (Get-Status Delete "/api/clientes/$($cliente.id)") 204 "DELETE /api/clientes arquiva cliente"
Assert-Equal (Invoke-Api Get "/api/clientes/$($cliente.id)").ativo $false "cliente arquivado fica inativo"
Assert-True ((Invoke-Api Get "/api/clientes/$($cliente.id)/vendas").Count -ge 1) "historico permanece apos arquivamento"

# H2 console acessivel com a sessao administrativa
$h2 = Invoke-WebRequest -Uri "$BaseUrl/h2-console" -WebSession $script:session -UseBasicParsing
Assert-Equal $h2.StatusCode 200 "console H2 acessivel com sessao"

# Logout
Assert-Equal (Get-Status Post "/api/auth/logout") 204 "logout retorna 204"
Assert-Equal (Get-Status Get "/api/clientes") 401 "sessao encerrada bloqueia a API"

Write-Host "`nTODOS OS $($script:ok) CHECKS PASSARAM.`n" -ForegroundColor Green

