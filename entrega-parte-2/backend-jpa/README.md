# Backend — O Brechó (JPA/H2)

API REST do brechó da Associação Nova Geração. O backend é Java 17 com Spring Boot 3.5, Spring Data JPA/Hibernate e H2. O frontend em `../frontend` é servido pelo próprio Spring Boot.

## Rodar

```powershell
mvn clean verify
mvn spring-boot:run
```

- Frontend e API: http://localhost:8081
- Health: `GET /health`
- Login: `admin` / `Admin@12345`
- Porta alternativa: `mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8082"`

`mvn clean verify` roda os 9 testes de integração. Depois de `package`, o JAR fica em `target/brecho-jpa-1.0.0.jar`.

## Login e CSRF

A API usa sessão HTTP e CSRF. O fluxo é:

1. `GET /api/auth/csrf` devolve `headerName` e `token`.
2. `POST /api/auth/login` recebe `username` e `password` como formulário, com o cookie da sessão e o header CSRF.
3. `GET /api/auth/csrf` de novo para renovar o token.
4. Envie o cookie `JSESSIONID` e o header CSRF em `POST`, `PUT`, `PATCH` e `DELETE`.

A coleção Postman já faz esses passos. O console H2 usa a mesma sessão.
Arquivo: [postman/O-Brecho-JPA.postman_collection.json](postman/O-Brecho-JPA.postman_collection.json).

## H2

O padrão é memória, com `create-drop` e seed automático:

- Console: http://localhost:8081/h2-console
- JDBC URL: `jdbc:h2:mem:brecho`
- Usuário: `sa`
- Senha: vazia

Para gravar em arquivo:

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=file
```

A URL passa a ser `jdbc:h2:file:./data/brecho` e o Hibernate usa `update`.

O seed cria 3 funcionários, 2 categorias, 1 cliente, 1 doação com 4 peças (pendente, disponível, vendida e descartada), 1 venda e 1 pagamento. Os UUIDs mudam a cada execução; pegue os IDs pelos endpoints de listagem.

## API

| Recurso | Rotas |
|---|---|
| Categorias | `GET/POST /api/categorias`, `GET/PUT/DELETE /api/categorias/{id}`, `GET /api/categorias/{id}/produtos` |
| Clientes | `GET/POST /api/clientes`, `GET/PUT/DELETE /api/clientes/{id}`, `GET /api/clientes/{id}/vendas` |
| Equipe | `GET/POST /api/equipe`, `GET/PUT/DELETE /api/equipe/{id}` |
| Doações | `GET/POST /api/doacoes`, `GET/PUT/DELETE /api/doacoes/{id}`, `GET /api/doacoes/{id}/produtos` |
| Produtos | `GET/POST /api/produtos`, `GET/PUT/DELETE /api/produtos/{id}`, `PATCH /api/produtos/{id}/localizacao` |
| Triagem | `POST /api/triagens/{id}/aprovar`, `/descartar`, `/reavaliar` |
| Vendas | `POST/GET /api/vendas`, `GET /api/vendas/{id}`, `GET /api/vendas?clienteId=...` |

Respostas: `201` com `Location` ao criar, `200` ao consultar/editar, `204` ao excluir/arquivar. Erros: `400` validação ou JSON inválido, `401` sem sessão, `403` sem CSRF, `404` não encontrado, `409` conflito e `422` regra de negócio.

Venda é imutável: `PUT` e `DELETE` retornam `405`.

## Exemplos

Os IDs abaixo são placeholders. Consulte `/api/equipe`, `/api/clientes`, `/api/categorias` e `/api/doacoes` antes.

**Cliente**

```json
{"nome":"Maria Demo","telefone":"15999991234","email":"maria@example.test","observacoes":""}
```

**Doação com peça**

```json
{"origem":"Comunidade","observacoes":"","recebidaPorId":"UUID_FUNCIONARIO",
 "produtos":[{"nome":"Blusa","descricao":"Algodão","tamanho":"M","marca":"Sem marca",
              "condicao":"BOM","observacoes":""}]}
```

A peça nasce `PENDENTE`, com `doacaoId` preenchido.

**Aprovar na triagem**

```json
{"categoriaId":"UUID_CATEGORIA","preco":35.50,"localizacao":"Arara A"}
```

**Venda**

```json
{"clienteId":"UUID_CLIENTE","funcionarioId":"UUID_FUNCIONARIO",
 "produtoIds":["UUID_PECA"],"metodo":"PIX"}
```

O total é calculado no servidor. A resposta traz `total`, `itens` e `pagamento`. A peça vira `VENDIDO`; repetir a venda retorna `409`.

## Modelo

São 8 entidades e 8 chaves estrangeiras. O diagrama está em [DER.md](DER.md).

- Funcionário 1:N doação (`doacoes.recebida_por_id`).
- Doação 1:N peça (`produtos.doacao_id`); `Doacao.produtos` é o lado inverso.
- Categoria 1:N peça (`produtos.categoria_id`, opcional até a aprovação).
- Cliente 1:N venda (`vendas.cliente_id`) e funcionário 1:N venda (`vendas.funcionario_id`).
- Venda 1:N item (`itens_venda.venda_id`).
- Produto 1:0..1 item (`itens_venda.produto_id` é único).
- Venda 1:1 pagamento (`pagamentos.venda_id` é único).

Não há `@ManyToMany`. `ItemVenda` é a entidade associativa: guarda preço original e unitário e impede que a mesma peça seja vendida duas vezes. As respostas usam DTOs, então não há ciclo `Venda → Item → Venda`.

## Regras

- Peça nasce `PENDENTE`; aprovar exige categoria, preço maior que zero e localização.
- `DISPONIVEL → VENDIDO` é feito na venda. Peça `VENDIDO` não é editada nem excluída.
- Venda exige cliente ativo, funcionário ativo e fora da triagem, e peças disponíveis.
- Venda, itens, pagamento e baixa de estoque são gravados na mesma transação, com lock nas peças.
- Cliente e funcionário são arquivados; categoria/doação com peças não podem ser excluídas. O último administrador ativo é protegido.

## Testes

```powershell
mvn clean verify
```

São 9 testes: fluxo completo, validação, funcionário, erros de JSON e as 8 FKs via metadados JDBC. Para o teste HTTP com a aplicação rodando:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1
```

O smoke test executa 38 verificações e grava dados no H2 em memória. Reinicie o backend se quiser o seed limpo de novo.

## Limites

Login administrativo único, sem permissões por funcionário. Venda imutável, sem estorno. Sem paginação, relatórios, auditoria ou Swagger. Use apenas dados fictícios e não exponha o console H2.
