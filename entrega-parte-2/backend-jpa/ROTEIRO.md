# Roteiro de demonstração e defesa — O Brechó JPA/H2

## Antes de apresentar

1. Instale JDK 17+ e Maven; confirme `java -version` e `mvn -version`.
2. Na pasta `backend-jpa`, execute `mvn clean verify` e mostre o resultado
   **9 testes, 0 falhas** (`target/surefire-reports/`).
3. Inicie com `mvn spring-boot:run` e abra `http://localhost:8081/health`.
4. Abra o frontend `http://localhost:8081/` e entre com `admin` / `Admin@12345`.
5. Importe `postman/O-Brecho-JPA.postman_collection.json`; rode a coleção em ordem.
6. Abra `http://localhost:8081/h2-console` no mesmo navegador, com
   `jdbc:h2:mem:brecho`, `sa`, senha vazia.
7. Deixe aberto o DER (`DER.md`) e o README para consulta.

Se a porta estiver ocupada, use `--server.port=8082` e ajuste a variável `baseUrl` do
Postman e a URL do frontend.

## Roteiro de 10–15 minutos

1. **Contexto (1 min):** brechó da ANG; doações, triagem, estoque, clientes, vendas;
   o backend é Spring Boot com JPA/H2.
2. **Arquitetura (2 min):** mostre os pacotes `controller`, `service`, `repository`,
   `domain`, `dto`, `mapper`, `error`; explique que controller não acessa repository.
3. **Banco e seeding (2 min):** mostre o H2 com as 8 tabelas e os dados iniciais.
   Explique que o H2 em memória reinicia a demonstração e o seeding usa os serviços.
4. **CRUD e validação (2 min):** crie uma categoria e um cliente; edite; tente criar
   categoria com nome vazio e mostre o 400 com `erros.nome`; mostre o 409 de duplicidade.
5. **Relacionamento (3 min):** crie uma doação para o administrador com uma peça; mostre
   `doacaoId` na peça (FK), consulte `/api/doacoes/{id}/produtos`, aprove a peça e consulte
   `/api/categorias/{id}/produtos`.
6. **Venda transacional (2 min):** tente vender a peça pendente (409); aprove; venda com
   PIX; mostre `total`, `itens` e `pagamento`; consulte o histórico do cliente e o status
   `VENDIDO`; repita a venda (409).
7. **Integridade (1 min):** tente excluir categoria/doação com vínculo (409); arquive o
   cliente (204) e mostre que o histórico continua.
8. **Equipe (1 min):** crie/edite/arquive um funcionário; tente arquivar o último
   administrador (409).
9. **Encerramento (1 min):** 9 testes, smoke test com 38 checks, DER e limitações.

## Operações mínimas para a avaliação

- CRUD de uma entidade simples: **categoria** (POST/GET/GET id/PUT/DELETE).
- CRUD com arquivamento: **cliente** ou **funcionário**.
- Dois níveis de relacionamento: **doação → peças** e **categoria → peças**.
- Fluxo completo: **doação → triagem → venda → item → pagamento → estoque**.
- Uma operação de exclusão bloqueada por FK (409).
- Uma validação (400) e uma duplicidade (409).
- Inspeção do H2 com as consultas do `DER.md`.

## Perguntas que todos devem saber responder

**Por que Spring Data JPA?**
Porque os repositórios estendem `JpaRepository`, que já fornece CRUD, paginação e consultas
derivadas; o Hibernate gera o SQL e mapeia as tabelas para objetos. Isso reduz código de
persistência e mantém as regras nos services.

**Onde está a FK da doação para as peças?**
Em `produtos.doacao_id`. O lado proprietário é `Produto.doacao` (`@ManyToOne` +
`@JoinColumn`); `Doacao.produtos` é o lado inverso (`mappedBy = "doacao"`).

**Por que não usar `@ManyToMany` entre venda e produto?**
A peça é única e a venda precisa guardar preços históricos. Uma tabela de junção simples
perderia esses atributos e permitiria vender a mesma peça várias vezes. `ItemVenda` é uma
entidade associativa com `precoOriginal`/`precoUnitario` e FK única em `produto_id`.

**Por que `@OneToOne` no pagamento?**
Cada venda tem um pagamento consolidado; `pagamentos.venda_id` é UNIQUE. O lado
proprietário é `Pagamento.venda`; `Venda.pagamento` usa `mappedBy`.

**Como o sistema evita venda duplicada?**
O service bloqueia as peças com `PESSIMISTIC_WRITE`, confere o status `DISPONIVEL`, muda
para `VENDIDO` e grava venda/itens/pagamento na mesma transação. A FK única em
`itens_venda.produto_id` é a proteção adicional no banco.

**Por que usar DTOs?**
Para separar o contrato HTTP do modelo JPA, validar a entrada e evitar ciclos de
serialização. As entidades não são serializadas; o mapper monta os records de saída.

**O que acontece ao excluir um cliente?**
Ele é arquivado (`ativo = false`), preservando vendas e histórico. Uma nova venda para ele
é recusada com 409. Categoria/doação só são excluídas se não tiverem vínculos.

**Por que H2?**
É embarcado, não exige instalação e permite inspecionar tabelas/FKs na avaliação. Em
memória, o seeding é reproduzível; o profile `file` permite persistência quando necessário.

**Onde estão as validações?**
Nos records de `Dtos.java` (`@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Pattern`,
`@DecimalMin`, `@Digits`, `@NotEmpty`). O `ApiErrors` converte os erros em
`application/problem+json` com mensagens em português.

**Onde estão as regras de negócio?**
Nos services (`CadastroService`, `EstoqueService`, `VendaService`) e em métodos das
entidades (`aprovar`, `descartar`, `reavaliar`, `vender`, `arquivar`). Controllers apenas
traduzem HTTP.

## Divisão sugerida entre os integrantes

- **Integrante 1:** arquitetura, execução, H2 e seeding.
- **Integrante 2:** entidades, DER, FKs e justificativa de cardinalidades.
- **Integrante 3:** CRUD, DTOs, Mappers, validações e tratamento de erros.
- **Integrante 4:** fluxo de triagem/venda, transações, locks, testes e Postman.

Todos devem conseguir rodar a aplicação, executar a coleção e explicar o DER e os JSONs.

## Checklist final

- [ ] `mvn clean verify` com 9 testes verdes.
- [ ] Backend inicia em 8081 e `/health` responde `UP`.
- [ ] Frontend e H2 Console acessíveis.
- [ ] Coleção Postman executada do início ao fim.
- [ ] Smoke test com 38 checks aprovado.
- [ ] Diagrama e FKs explicados.
- [ ] JSONs de entrada/saída e regras de negócio dominados por todos.
