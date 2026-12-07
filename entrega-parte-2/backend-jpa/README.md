# O Brechó — ANG | Backend JPA/H2

Backend do Projeto Integrador de ADS da Fatec Sorocaba para o brechó da Associação Nova
Geração. O domínio é o mesmo do projeto original
[O-Brechó](https://github.com/ThiagoCrtz/o-brecho): receber doações, triar e precificar
peças, controlar estoque, cadastrar clientes e registrar vendas com pagamento.

Esta entrega é uma versão acadêmica independente, focada em **Java, Spring Boot, API REST,
CRUD, Spring Data JPA, DTOs, Mappers, Bean Validation, seeding, H2 e relacionamentos JPA**.
O frontend local em HTML/CSS/JavaScript é servido pelo Spring Boot apenas para facilitar a
demonstração; todas as operações passam pela API.

**Equipe:** Arthur Mendes Entsev, Eduardo Kioshi Yasuoka, Gustavo Henrique Oliveira da Silva
e Thiago Pereira Cortez. **Parceiro:** Associação Nova Geração.
**Versão:** 1.0.0.

## 1. Requisitos e execução

- JDK 17 ou superior (a entrega foi verificada com JDK 21).
- Maven 3.6.3 ou superior.
- Acesso ao Maven Central na primeira compilação para baixar dependências.
- Não é necessário Node.js, PostgreSQL, Docker ou arquivo `.env`.

Na pasta `backend-jpa`:

```powershell
mvn clean verify
mvn spring-boot:run
```

`mvn clean verify` compila, executa os 9 testes de integração e gera o JAR. Para iniciar:

```powershell
mvn spring-boot:run
```

Abra **http://localhost:8081/** e entre com `admin` / `Admin@12345`.
A API responde em **http://localhost:8081/api** e o health check é
**http://localhost:8081/health** → `{"status":"UP"}`.

Para rodar o JAR já empacotado:

```powershell
java -jar target/brecho-jpa-1.0.0.jar
```

Se a porta 8081 estiver ocupada:

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8082"
```

A coleção Postman usa `http://localhost:8081` por padrão; altere a variável `baseUrl` se
trocar a porta. O projeto escuta em todas as interfaces locais; não exponha a API ou o
console H2 publicamente.

### Credenciais de demonstração

O login é único e administrativo, independente dos funcionários cadastrados no H2. As
credenciais podem ser alteradas antes de iniciar o servidor:

```powershell
$env:BRECHO_ADMIN_USER = 'admin'
$env:BRECHO_ADMIN_PASSWORD = 'SuaSenhaForteAqui'
mvn spring-boot:run
```

## 2. Banco H2

Por padrão o backend usa **H2 em memória**, com `ddl-auto=create-drop` e seeding automático.
Isso garante uma demonstração reproduzível: ao reiniciar, o banco volta ao mesmo conjunto
de dados, sem lixo de execuções anteriores.

Console: **http://localhost:8081/h2-console**

- Driver: `org.h2.Driver`
- JDBC URL: `jdbc:h2:mem:brecho`
- Usuário: `sa`
- Senha: vazia

O console é protegido pela mesma sessão administrativa da API. Entre primeiro no frontend
em `http://localhost:8081/` e depois abra o console no mesmo navegador.

Para persistir os dados em arquivo local (opcional):

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=file
```

Nesse modo a URL do console é `jdbc:h2:file:./data/brecho` e o Hibernate usa `update`.
O arquivo é criado em `backend-jpa/data/`. Para reiniciar a demonstração, pare o servidor e
renomeie a pasta `data` (não apague dados que queira preservar).

### Dados iniciais (seeding)

`DemoSeed` executa apenas quando a tabela de funcionários está vazia e usa os próprios
serviços da aplicação, portanto respeita as regras de negócio:

- 3 funcionários: Administrador Demo, Atendente Demo e Triagem Demo;
- 2 categorias: Roupas e Calçados;
- 1 cliente: Cliente Demo;
- 1 doação com 4 peças: uma vendida, uma disponível, uma pendente e uma descartada;
- 1 venda com item, pagamento PIX e baixa de estoque.

Os UUIDs são gerados a cada execução. Consulte `GET /api/equipe`, `GET /api/doacoes`,
`GET /api/produtos` e `GET /api/categorias` para copiar os IDs usados nos exemplos.

## 3. Arquitetura

```text
Controller  →  Service  →  Repository  →  JPA/Hibernate  →  H2
                   │
                   └────→ Mapper → DTOs de saída
```

| Pacote | Responsabilidade |
|---|---|
| `domain` | Entidades JPA, enums e métodos de transição de estado. |
| `repository` | Interfaces `JpaRepository<Entidade, UUID>`, consultas derivadas e locks pessimistas. |
| `service` | Regras de negócio, validações de domínio e transações. |
| `controller` | Contrato HTTP, status, `Location` e `@Valid`. |
| `dto` | Records de entrada com Bean Validation e records de saída sem entidades. |
| `mapper` | Conversão explícita entidade → DTO; nenhuma entidade é serializada. |
| `config` | Spring Security, seeding e aplicação. |
| `error` | `ProblemDetail` (RFC 7807) e mensagens de validação por campo. |

As entidades têm construtores protegidos, campos privados e acesso por getters/métodos de
negócio (`aprovar`, `descartar`, `reavaliar`, `vender`, `arquivar`). Os controllers não
acessam repositórios.

## 4. Modelo de dados e relacionamentos JPA

O diagrama completo, a justificativa de cardinalidade e as consultas de inspeção estão em
[DER.md](DER.md). Resumo:

```mermaid
erDiagram
    FUNCIONARIOS ||--o{ DOACOES : recebe
    DOACOES ||--o{ PRODUTOS : contem
    CATEGORIAS o|--o{ PRODUTOS : classifica
    CLIENTES ||--o{ VENDAS : realiza
    FUNCIONARIOS ||--o{ VENDAS : registra
    VENDAS ||--|{ ITENS_VENDA : contem
    PRODUTOS ||--o| ITENS_VENDA : vendido_em
    VENDAS ||--|| PAGAMENTOS : recebe
```

| Associação | Cardinalidade | Lado proprietário | Chave estrangeira |
|---|---|---|---|
| Funcionário → doação | 1:N | `Doacao.recebidaPor` (`@ManyToOne`) | `doacoes.recebida_por_id` |
| Doação → produto | 1:N | `Produto.doacao` (`@ManyToOne`) | `produtos.doacao_id` |
| Categoria → produto | 1:N opcional | `Produto.categoria` (`@ManyToOne`) | `produtos.categoria_id` |
| Cliente → venda | 1:N | `Venda.cliente` (`@ManyToOne`) | `vendas.cliente_id` |
| Funcionário → venda | 1:N | `Venda.funcionario` (`@ManyToOne`) | `vendas.funcionario_id` |
| Venda → item | 1:N | `ItemVenda.venda` (`@ManyToOne`) | `itens_venda.venda_id` |
| Produto → item | 1:0..1 | `ItemVenda.produto` (`@OneToOne`) | `itens_venda.produto_id` (UNIQUE) |
| Venda → pagamento | 1:1 | `Pagamento.venda` (`@OneToOne`) | `pagamentos.venda_id` (UNIQUE) |

- `Doacao.produtos`, `Venda.itens` e `Venda.pagamento` são os lados inversos com
  `mappedBy`; a chave estrangeira fica sempre no lado proprietário.
- `ItemVenda` é uma entidade associativa: guarda preço original e preço unitário e impede
  que a mesma peça seja vendida duas vezes (FK única em `produto_id`).
- `Pagamento` tem FK única para venda; venda, itens, pagamento e baixa de estoque são
  gravados na mesma transação.
- Não há `@ManyToMany` artificial. A relação venda–produto precisa de atributos próprios
  (preços históricos), por isso é modelada por `ItemVenda`. A justificativa está no DER.
- As respostas usam DTOs específicos, sem navegar de filho para pai, eliminando ciclos de
  serialização.

## 5. API REST e CRUD

Todas as rotas operacionais exigem sessão administrativa. Escritas exigem token CSRF.

| Recurso | Rotas | Operações |
|---|---|---|
| Categorias | `/api/categorias`, `/api/categorias/{id}` | `GET`, `POST`, `GET/{id}`, `PUT`, `DELETE` |
| Clientes | `/api/clientes`, `/api/clientes/{id}` | `GET`, `POST`, `GET/{id}`, `PUT`, `DELETE` (arquivamento lógico) |
| Funcionários | `/api/equipe`, `/api/equipe/{id}` | `GET`, `POST`, `GET/{id}`, `PUT`, `DELETE` (arquivamento lógico) |
| Doações | `/api/doacoes`, `/api/doacoes/{id}` | `GET`, `POST`, `GET/{id}`, `PUT`, `DELETE` (sem peças) |
| Produtos | `/api/produtos`, `/api/produtos/{id}` | `GET`, `POST`, `GET/{id}`, `PUT`, `DELETE` (somente pendente) |
| Triagem | `/api/triagens/{id}/aprovar`, `/descartar`, `/reavaliar` | `POST` |
| Localização | `/api/produtos/{id}/localizacao` | `PATCH` |
| Vendas | `/api/vendas`, `/api/vendas/{id}` | `POST`, `GET`, `GET/{id}` (venda concluída é imutável) |
| Doação → peças | `/api/doacoes/{id}/produtos` | `GET` |
| Categoria → peças | `/api/categorias/{id}/produtos` | `GET` |
| Cliente → vendas | `/api/clientes/{id}/vendas` | `GET` |
| Health | `/health` | `GET` (público) |

Filtros: `GET /api/produtos?status=DISPONIVEL` e `GET /api/vendas?clienteId=UUID`.

Status utilizados:

| HTTP | Uso |
|---|---|
| 200 | Consulta ou atualização bem-sucedida. |
| 201 | Criação, com `Location` para o recurso. |
| 204 | Exclusão/arquivamento, login e logout. |
| 400 | JSON inválido, campo inválido, UUID/enum inválido. |
| 401 | Sessão ausente, expirada ou credenciais incorretas. |
| 403 | Falta do token CSRF. |
| 404 | Registro inexistente. |
| 409 | Duplicidade, estado incompatível ou vínculo que impede exclusão. |
| 422 | Regra de negócio não atendida (ex.: telefone normalizado com menos de 8 ou mais de 15 dígitos). |

Erros usam `application/problem+json`, com `title`, `detail` e, na validação, o mapa
`erros` (campo → mensagem).

## 6. Autenticação e CSRF

1. `GET /api/auth/csrf` (público) → `{ "headerName": "...", "token": "..." }`.
2. `POST /api/auth/login` com `Content-Type: application/x-www-form-urlencoded`,
   `username=admin&password=Admin%4012345`, o cookie da sessão e o cabeçalho CSRF.
   Resposta `204`; senha incorreta `401`.
3. `GET /api/auth/csrf` novamente para renovar o token após o login.
4. `GET /api/auth/me` → usuário autenticado.
5. Envie o cookie `JSESSIONID` em todas as chamadas e, em `POST/PUT/PATCH/DELETE`, o
   cabeçalho CSRF retornado.
6. `POST /api/auth/logout` encerra a sessão (204).

A coleção Postman automatiza esses passos. O console H2 também exige essa sessão.

## 7. Demonstração prática

### Opção A — Postman (recomendada)

1. Suba a aplicação com H2 em memória (`mvn spring-boot:run`).
2. Importe `postman/O-Brecho-JPA.postman_collection.json`.
3. Execute a coleção em ordem com o **Collection Runner**, mantendo cookies habilitados.
4. A coleção autentica, cria categoria/cliente/doação, tenta vender peça pendente (409),
   aprova a peça, vende com pagamento, confere estoque/histórico e testa exclusões (204/409).
5. Abra o H2 Console e execute as consultas da seção 9.

### Opção B — frontend

1. Abra `http://localhost:8081/` e entre com `admin` / `Admin@12345`.
2. Receba uma doação com pelo menos uma peça.
3. Aprove a peça na triagem, informando categoria, preço e localização.
4. Registre uma venda para o cliente ativo.
5. Confira o estoque, o histórico do cliente e os detalhes de venda/pagamento.
6. Abra o H2 Console e inspecione as tabelas.

### Opção C — smoke test automatizado

Com a aplicação rodando:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1
```

O script executa 38 verificações reais via HTTP, incluindo login/CSRF, CRUD de funcionário,
validação, doação → peça, triagem, venda → item → pagamento, baixa de estoque, integridade
referencial, arquivamento de cliente, console H2 e logout.

### Exemplos de requisições

Os IDs abaixo são placeholders; copie os UUIDs reais dos endpoints de listagem. O projeto
usa datas e IDs gerados pelo servidor.

**Criar cliente**

```http
POST /api/clientes
Content-Type: application/json
X-CSRF-TOKEN: <token>

{"nome":"Maria Demo","telefone":"15999991234","email":"maria@example.test","observacoes":"Cadastro de demonstração"}
```

Resposta `201` com `id`, dados normalizados e `ativo: true`.

**Criar funcionário**

```http
POST /api/equipe
Content-Type: application/json
X-CSRF-TOKEN: <token>

{"nome":"Atendente Demo 2","perfil":"ATENDENTE","ativo":true}
```

`PUT /api/equipe/{id}` edita nome/perfil/situação; `DELETE /api/equipe/{id}` arquiva.
O sistema recusa (409) arquivar ou rebaixar o último administrador ativo.

**Receber doação com peças** (relacionamento Funcionário 1:N Doação 1:N Produto)

```http
POST /api/doacoes
Content-Type: application/json
X-CSRF-TOKEN: <token>

{"origem":"Comunidade","observacoes":"Doação de roupas","recebidaPorId":"<UUID_FUNCIONARIO>",
 "produtos":[{"nome":"Blusa","descricao":"Algodão","tamanho":"M","marca":"Sem marca",
              "condicao":"BOM","observacoes":""}]}
```

Resposta `201` com `id`, `recebidaPorId` e `produtos`; cada peça nasce `PENDENTE`, com
`categoriaId: null` e `preco: 0`. `GET /api/doacoes/{id}/produtos` consulta a relação.

**Aprovar peça na triagem**

```http
POST /api/triagens/<UUID_PECA>/aprovar
Content-Type: application/json
X-CSRF-TOKEN: <token>

{"categoriaId":"<UUID_CATEGORIA>","preco":35.50,"localizacao":"Arara A"}
```

Resposta `200` com status `DISPONIVEL` e a categoria.

**Registrar venda**

```http
POST /api/vendas
Content-Type: application/json
X-CSRF-TOKEN: <token>

{"clienteId":"<UUID_CLIENTE>","funcionarioId":"<UUID_FUNCIONARIO>",
 "produtoIds":["<UUID_PECA>"],"metodo":"PIX"}
```

Resposta `201` com `total`, `itens` e `pagamento`. O total é calculado no servidor; a peça
passa para `VENDIDO`; tentar vender de novo retorna 409. `GET /api/clientes/{id}/vendas`
devolve o histórico, inclusive após o arquivamento do cliente.

**Erro de validação**

```json
{
  "type": "about:blank",
  "title": "Erro de validação",
  "status": 400,
  "detail": "Confira os campos informados.",
  "instance": "/api/categorias",
  "erros": {"nome": "Informe o nome da categoria."}
}
```

## 8. Regras de negócio principais

- Peça nasce `PENDENTE`; só pode ser aprovada/descartada nesse estado.
- Aprovação exige categoria, preço maior que zero e localização.
- Peça `DESCARTADO` pode ser reavaliada; a reavaliação limpa categoria e preço.
- Peça `VENDIDO` não pode ser editada nem excluída.
- Venda exige cliente ativo, funcionário ativo e não-TRIAGEM, e peças `DISPONIVEL`.
- O total é a soma dos preços atuais; o item guarda o preço histórico.
- Venda, item, pagamento e baixa de estoque são atômicos; locks pessimistas nas peças
  evitam venda duplicada em concorrência.
- Cliente e funcionário são arquivados (exclusão lógica) para preservar vendas/doações.
- Categoria/doação com peças vinculadas não podem ser excluídas (409).
- Telefone e e-mail são normalizados e exclusivos, inclusive para clientes arquivados.
- É obrigatório manter ao menos um administrador ativo.

## 9. Testes e evidências

```powershell
mvn clean verify
```

Resultado verificado nesta entrega: **9 testes, 0 falhas** (8 de integração da API/JPA e 1
de autenticação/CSRF). Relatórios em `target/surefire-reports/`.

O teste `esquemaTemTabelasEForeignKeys` consulta o metadado JDBC e confirma as 8 chaves
estrangeiras. O teste `doacaoProdutoVendaPagamentoEIntegridade` percorre o fluxo completo
doação → peça → triagem → venda → item → pagamento → estoque/histórico.

Smoke test HTTP: **38 verificações**, executado com a aplicação em memória.

### Consultas para a avaliação no H2

```sql
SELECT TABLE_NAME, CONSTRAINT_NAME, CONSTRAINT_TYPE
FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = 'PUBLIC'
ORDER BY TABLE_NAME, CONSTRAINT_TYPE;

SELECT P.ID, P.NOME, P.STATUS, D.ORIGEM, C.NOME AS CATEGORIA
FROM PRODUTOS P
JOIN DOACOES D ON P.DOACAO_ID = D.ID
LEFT JOIN CATEGORIAS C ON P.CATEGORIA_ID = C.ID;

SELECT V.ID, V.TOTAL, I.PRODUTO_ID, I.PRECO_UNITARIO, P.METODO, P.VALOR
FROM VENDAS V
JOIN ITENS_VENDA I ON I.VENDA_ID = V.ID
JOIN PAGAMENTOS P ON P.VENDA_ID = V.ID;
```

## 10. Checklist da disciplina

| Critério avaliado | Evidência nesta entrega |
|---|---|
| Arquitetura Spring Boot e camadas | Pacotes `controller`, `service`, `repository`, `domain`, `dto`, `mapper`, `config`, `error`; controllers sem acesso a repository. |
| API REST e CRUD funcional | CRUD de categorias, clientes, funcionários, doações e produtos; consultas e vendas; status 200/201/204/400/401/403/404/409/422; smoke test. |
| Modelagem e relacionamentos JPA | 8 entidades, 8 FKs, `@ManyToOne`/`@OneToMany`/`@OneToOne`, lados proprietários e DER. |
| DTOs, Mappers e validações | `Dtos.java`, `BrechoMapper`, Bean Validation com mensagens em português e `ApiErrors`. |
| Regras de negócio e dados iniciais | Transições de status, venda transacional, locks, arquivamento, proteção do último admin e `DemoSeed`. |
| README, execução e demonstração | Este README, H2 em memória, Postman, frontend, smoke test, DER e roteiro. |

## 11. Limites

- Versão acadêmica local; não é um sistema de produção.
- Há um único login administrativo; os funcionários do H2 são referências de negócio, não
  contas autenticadas com permissões individuais.
- Vendas concluídas são imutáveis (sem estorno, desconto ou cancelamento).
- Não há paginação, relatórios, auditoria ou idempotência por chave.
- Swagger/OpenAPI não está incluído; a demonstração usa Postman, o frontend e o smoke test.
- Use apenas dados fictícios. Não exponha a API nem o console H2 publicamente.
