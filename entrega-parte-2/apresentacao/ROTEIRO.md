# Guia operacional — apresentação (10 min)

**Falas e conteúdo dos slides:** `apresentacao/FALAS.md`.
**Slides:** `apresentacao/index.html` — 8 slides, branco e preto.
**PDF:** `apresentacao/O-Brecho-Parte2.pdf`.
**Controles:** ← → navegar · N notas · P PDF.

## Divisão

| Tempo | Quem | Slides |
|---:|---|---|
| 0:00–2:30 | **Gustavo** | 1–2: título e fluxo |
| 2:30–5:00 | **Thiago** | 3–4: arquitetura e modelo |
| 5:00–7:30 | **Arthur** | 5–6: API e DTOs/validação |
| 7:30–10:00 | **Eduardo** | 7–8: regras, demo e testes |

## Cobertura dos requisitos do professor

| Requisito | Onde aparece |
|---|---|
| Java e orientação a objetos | Slide 3: entidades com estado e métodos de negócio |
| Spring Boot | Slide 3: aplicação executável, injeção de dependência |
| API REST e status HTTP | Slide 5: verbos, 201/204/400/401/403/404/409/422, 405 em venda |
| CRUD | Slide 5: cinco recursos; venda imutável |
| Spring Data JPA | Slides 3 e 4: `JpaRepository`, entidades e relacionamentos |
| Services | Slide 3: regra e transação fora do controller |
| DTOs e Mappers | Slide 6: records, saída e mapper explícito |
| Bean Validation | Slide 6: `@NotNull`, `@DecimalMin`, `@NotBlank` |
| Seeding | Slide 7: dados iniciais reproduzíveis |
| H2 | Slide 7: memória, `create-drop`, `/h2-console` |
| Relacionamentos JPA, cardinalidade, dono e FK | Slide 4 + `DER.md` |
| Diagrama de entidades | `DER.md`; slide 4 traz o mapa resumido. Abrir se pedirem. |
| Fluxo relacional por endpoint | Slide 5: endpoints de relação; slide 8: demo |
| Evitar ciclos de serialização | Slide 6: DTOs, sem entidade serializada |
| README, execução e demonstração | Slide 8: README, DER, Postman, H2 |
| Testes e evidências | Slide 8: 9 testes, 38 checks |
| Limitações | Slide 8: login único, venda imutável |

## Demo — slide 8 (1:20)

Deixe pronto antes: backend rodando, frontend logado, H2 Console conectado e Postman com a
coleção importada. Para ganhar tempo, **pré-execute** login, `02 - Funcionários`,
`03 - Criar categoria`, `08 - Criar cliente` e `10 - Receber doação`. Durante a fala,
execute só o essencial:

1. **5 s:** `GET /health` → `UP`.
2. **10 s:** mostre a doação criada: peça `PENDENTE` e `doacaoId` na peça.
3. **15 s:** `14 - Recusar venda pendente` → **409**.
4. **10 s:** `15 - Aprovar triagem` → `DISPONIVEL`.
5. **15 s:** `17 - Venda com pagamento` → **201**; mostre `total`, `itens[0]` e `pagamento`.
6. **10 s:** `19 - Confirmar baixa` → peça `VENDIDO`.
7. **15 s:** H2 Console → oito tabelas e oito FKs; mostre o `JOIN` de doação/peça.

Se o Postman falhar, use o frontend: Triagem → aprovar; Vendas → vender; Estoque → conferir.
O 409 pode ser explicado ou mostrado depois; não trave a apresentação por causa dele.

## Checklist 10 minutos antes

- [ ] Backend reiniciado, `GET /health` = `UP`.
- [ ] Login `admin` / `Admin@12345` funcionando.
- [ ] Postman importado, cookies habilitados e setup pré-executado.
- [ ] H2 Console conectado em `jdbc:h2:mem:brecho`, `sa`, senha vazia.
- [ ] Slides abertos no slide 1; PDF de backup aberto.
- [ ] Cronômetro: 2:30, 5:00, 7:30, 10:00.
- [ ] Cada pessoa sabe seus dois slides e a frase de passagem.

## Plano B

- **Postman sem sessão/CSRF:** refaça o login; se persistir, use o frontend.
- **H2 não conecta:** confira a URL e faça login no frontend antes.
- **Servidor não sobe:** mostre `mvn clean verify` (9/9), o DER e o README; não invente demo.
- **Tempo curto:** pule detalhes do slide 7 e vá direto para a demo.
- **Tempo sobrando:** mostre o DER e o smoke test (38 checks).

## Respostas rápidas

- **Onde está a FK da doação?** Em `produtos.doacao_id`; `Produto.doacao` é o dono e
  `Doacao.produtos` é `mappedBy`.
- **Por que não ManyToMany?** A peça é única e o item guarda preço histórico; `ItemVenda`
  tem atributos próprios e `produto_id` UNIQUE.
- **Como evita venda duplicada?** Lock pessimista + status `DISPONIVEL` + FK única, na mesma
  transação.
- **Por que DTO?** Contrato estável, validação na entrada e ausência de ciclos JPA.
- **Por que H2?** Embarcado, reproduzível e fácil de inspecionar na avaliação.
- **Venda tem PUT/DELETE?** Não; é imutável por design e retorna 405.
- **O que é o smoke test?** Script HTTP real com 38 checks; complementa os 9 testes JUnit.
- **Onde estão as regras?** Nos services e nos métodos das entidades; controllers só
  traduzem HTTP.
