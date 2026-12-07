# Checklist de avaliação — Parte 2 (70%)

Mapa entre os critérios da disciplina e as evidências desta entrega. Versão 1.0.0.

## Critérios e evidências

| Critério | Pontos | Situação | Onde comprovar |
|---|---:|---|---|
| Arquitetura Spring Boot e organização das camadas | 1,5 | Atendido | `src/main/java/...`: `controller`, `service`, `repository`, `domain`, `dto`, `mapper`, `config`, `error`. Controllers dependem de services; services dependem de repositories; entidades não são serializadas. |
| API REST e CRUD funcional | 2,0 | Atendido | CRUD de categorias, clientes, funcionários, doações e produtos; vendas; consultas relacionais. Status 200/201/204/400/401/403/404/409/422. Coleção Postman + `scripts/smoke-test.ps1` (38 checks). |
| Modelagem e relacionamentos JPA | 2,5 | Atendido | 8 entidades, 8 FKs, `@ManyToOne`, `@OneToMany`, `@OneToOne`, lados proprietários e `DER.md`. Teste `esquemaTemTabelasEForeignKeys` valida as FKs via JDBC. |
| DTOs, Mappers e validações | 1,5 | Atendido | `dto/Dtos.java` com Bean Validation e mensagens em português; `mapper/BrechoMapper`; `error/ApiErrors` com `application/problem+json` e mapa `erros`. |
| Regras de negócio e dados iniciais | 1,0 | Atendido | Transições de status, venda transacional com locks, arquivamento lógico, proteção do último administrador e `config/DemoSeed`. |
| README, execução e demonstração | 1,5 | Atendido | `README.md` (raiz e backend), `DER.md`, `ROTEIRO.md`, H2 em memória, Postman, frontend e smoke test. |

## Requisitos técnicos do semestre

| Conteúdo | Evidência |
|---|---|
| Java e orientação a objetos | Entidades encapsuladas com construtor protegido, getters e métodos de negócio; enums; records. |
| Spring Boot | `BrechoApplication`, `pom.xml`, `mvn spring-boot:run` e JAR executável. |
| API REST | Endpoints em `/api`, verbos HTTP, `Location`, status e erros RFC 7807. |
| CRUD | POST/GET/GET id/PUT/DELETE nas entidades principais; venda imutável documentada. |
| Spring Data JPA | Repositórios `JpaRepository<Entidade, UUID>` e consultas derivadas (`findByStatus`, `findByDoacaoId`, etc.). |
| Services | `CadastroService`, `EstoqueService`, `VendaService`; regras fora dos controllers. |
| DTOs e Mappers | Records de entrada/saída e mapper explícito. |
| Bean Validation | `@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Pattern`, `@DecimalMin`, `@Digits`, `@NotEmpty`; mensagens em português. |
| Seeding | `DemoSeed` cria 3 funcionários, 2 categorias, cliente, doação com 4 peças, venda e pagamento. |
| H2 | Em memória por padrão, `ddl-auto=create-drop`, console em `/h2-console`, profile `file` opcional. |
| Relacionamentos JPA | 8 FKs reais; consultas `/doacoes/{id}/produtos`, `/categorias/{id}/produtos`, `/clientes/{id}/vendas`; fluxo completo no Postman/smoke. |

## Checklist de entrega da disciplina

- [x] Seminário e demonstração JPA preparados (`ROTEIRO.md`).
- [x] Repositório do PI atualizado (esta pasta; publique e informe o commit).
- [x] Backend inicia e executa com H2 de avaliação.
- [x] Controller, Service e Repository organizados.
- [x] CRUD e endpoints principais demonstráveis.
- [x] DTOs, Mappers e validações implementados.
- [x] Diagrama e relacionamentos JPA documentados (`DER.md`).
- [x] Operação de relacionamento testada (doação → peça → venda → pagamento).
- [x] README e exemplos de requisições concluídos.
- [ ] Todos os integrantes preparados para apresentar (treinar o roteiro).

## Comandos de verificação

```powershell
cd backend-jpa
mvn clean verify
mvn spring-boot:run
# em outro terminal, com a aplicação rodando:
powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1
```

Resultados esperados: **9 testes, 0 falhas** e **38 checks aprovados**.

## Evidências de relacionamento para a banca

1. `POST /api/doacoes` com `recebidaPorId` e `produtos[]` → resposta com `doacaoId` em cada peça.
2. `GET /api/doacoes/{id}/produtos` → peças da doação.
3. `POST /api/triagens/{id}/aprovar` → peça `DISPONIVEL` com `categoriaId`.
4. `GET /api/categorias/{id}/produtos` → peça classificada.
5. `POST /api/vendas` → venda com `itens[].produtoId` e `pagamento`.
6. `GET /api/clientes/{id}/vendas` → histórico.
7. H2: `SELECT ... FROM PRODUTOS JOIN DOACOES ... JOIN CATEGORIAS ...`.
