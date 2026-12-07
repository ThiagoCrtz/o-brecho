# Falas — apresentação (8 slides)

Controles: **← →** navegar · **N** notas · **P** PDF.
Este documento tem só o que está na tela e o que cada um fala.

## Divisão

| Tempo | Quem | Slides |
|---:|---|---|
| 0:00–2:30 | **Gustavo** | 1–2 |
| 2:30–5:00 | **Thiago** | 3–4 |
| 5:00–7:30 | **Arthur** | 5–6 |
| 7:30–10:00 | **Eduardo** | 7–8 |

---

## Slide 1 — Backend JPA

**Quem:** Gustavo · 0:00–0:20

**Na tela:**
- BACKEND JPA
- DOAÇÕES · TRIAGEM · ESTOQUE · VENDAS

**Fala:**
“Bom dia. Eu sou o Gustavo e abro a apresentação. Este é o backend do brechó: Java com Spring Boot, JPA e H2. A equipe é Arthur, Eduardo, Thiago e eu. A demo roda local.”

**Se travar:** backend · stack · equipe.

---

## Slide 2 — Fluxo

**Quem:** Gustavo · 0:20–2:30

**Na tela:**
- FLUXO
- DOAÇÃO → PEÇA PENDENTE
- TRIAGEM → DISPONÍVEL OU DESCARTADA
- VENDA → ITEM + PAGAMENTO + BAIXA

**Fala:**
“O fluxo tem três passos. A peça entra pela doação e nasce pendente. Na triagem ganha categoria, preço e localização, e vira disponível ou descartada. Só depois pode ser vendida. Isso evita vender peça que ainda não foi avaliada.”

**Se travar:** entra · triagem · venda.

**Transição:** “Thiago mostra a arquitetura e o modelo.”

---

## Slide 3 — Arquitetura

**Quem:** Thiago · 2:30–3:45

**Na tela:**
- ARQUITETURA
- CONTROLLER → SERVICE → REPOSITORY → JPA → H2
- JAVA/OO · ENTIDADES COM ESTADO
- SPRING BOOT · APLICAÇÃO EXECUTÁVEL
- SERVICE · REGRAS E TRANSAÇÕES

**Fala:**
“O caminho é controller, service, repository, JPA e H2. O controller só recebe HTTP. O service decide e controla a transação. O repository persiste. Java e orientação a objetos aparecem nas entidades, com estado e métodos de negócio.”

**Se travar:** camadas · service · entidades.

---

## Slide 4 — Modelo

**Quem:** Thiago · 3:45–5:00

**Na tela:**
- MODELO
- FUNCIONÁRIO 1:N DOAÇÃO
- DOAÇÃO 1:N PEÇA
- CATEGORIA 1:N PEÇA
- FUNCIONÁRIO 1:N VENDA
- CLIENTE 1:N VENDA
- VENDA 1:N ITEM
- PRODUTO 1:0..1 ITEM
- VENDA 1:1 PAGAMENTO
- 8 TABELAS · 8 FKs · FK NO LADO N
- ITEM VENDA GUARDA PREÇO · SEM MANY-TO-MANY

**Código na tela:**
```java
@ManyToOne(optional = false)
@JoinColumn(name = "doacao_id")
private Doacao doacao;

@OneToMany(mappedBy = "doacao")
private List<Produto> produtos;
```

**Fala:**
“Aqui está o JPA. O Produto é o dono da FK: `@ManyToOne` com `@JoinColumn`. A lista em Doacao é o lado inverso, com `mappedBy`. Pagamento é 1:1. São oito tabelas e oito FKs; o DER tem o diagrama completo.”

**Se travar:** dono da FK · mappedBy · 8 FKs.

**Transição:** “Arthur mostra a API e os DTOs.”

---

## Slide 5 — API

**Quem:** Arthur · 5:00–6:15

**Na tela:**
- API
- CATEGORIAS · CLIENTES · EQUIPE · DOAÇÕES · PRODUTOS
- GET · POST · PUT · DELETE
- VENDAS · POST · GET
- 201 · 204 · 400 · 401 · 403 · 404 · 409 · 422
- /DOACOES/{ID}/PRODUTOS · /CATEGORIAS/{ID}/PRODUTOS · /CLIENTES/{ID}/VENDAS
- VENDA PUT/DELETE → 405

**Código na tela (resposta de venda):**
```json
{
  "total": 35.50,
  "itens": [
    { "produtoId": "..." }
  ],
  "pagamento": {
    "metodo": "PIX",
    "valor": 35.50
  }
}
```

**Fala:**
“O CRUD está em cinco recursos. Este JSON é a resposta de uma venda: total, itens e pagamento. A venda só tem POST e GET; não se edita. As relações têm endpoints próprios: doação/produtos, categoria/produtos e cliente/vendas.”

**Se travar:** CRUD · JSON · endpoints.

---

## Slide 6 — DTOs e validação

**Quem:** Arthur · 6:15–7:30

**Na tela:**
- DTOs E VALIDAÇÃO
- ENTRADA · RECORDS + BEAN VALIDATION
- SAÍDA · DTOs ESPECÍFICOS
- MAPPER · ENTIDADE ↔ DTO
- ERRO 400 · CAMPO + MENSAGEM
- SEM CICLOS DE SERIALIZAÇÃO

**Código na tela:**
```java
public record AprovarIn(
  @NotNull UUID categoriaId,
  @DecimalMin("0.01")
  BigDecimal preco,
  @NotBlank String localizacao
) {}
```

**Fala:**
“Este record é a entrada da triagem. `@NotNull`, `@DecimalMin` e `@NotBlank` validam antes do service. A saída é DTO, então não há ciclo venda-item-venda. O erro 400 volta com campo e mensagem.”

**Se travar:** record · validação · DTO.

**Transição:** “Eduardo fecha com as regras, a demo e os testes.”

---

## Slide 7 — Regras

**Quem:** Eduardo · 7:30–8:40

**Na tela:**
- REGRAS
- PENDENTE → DISPONÍVEL → VENDIDO
- VENDA ATÔMICA + LOCK
- 409 EM CONFLITO
- H2 EM MEMÓRIA + SEED
- HISTÓRICO PRESERVADO

**Código na tela:**
```java
@Transactional
public VendaOut vender(VendaIn in) {
  Produto p = produtos.lockById(id)
    .orElseThrow(...);
  if (p.getStatus() != DISPONIVEL)
    throw conflict();
  ...
}
```

**Fala:**
“Este é o método de venda. `@Transactional` abre a transação; `lockById` bloqueia a peça; se o status não for DISPONIVEL, dá conflito. Item, pagamento e baixa ficam na mesma transação. O H2 é em memória e o seed recria o cenário.”

**Se travar:** transação · lock · 409.

---

## Slide 8 — Demonstração

**Quem:** Eduardo · 8:40–10:00

**Na tela:**
- DEMONSTRAÇÃO
- DOAÇÃO → 409 → VENDA → H2
- 9 TESTES · 38 CHECKS
- 8 TABELAS · 8 FKs
- README · DER · POSTMAN
- LIMITES · LOGIN ÚNICO · VENDA IMUTÁVEL
- PERGUNTAS?

**Fala:**
“Vou mostrar o fluxo: a doação, a tentativa de vender pendente, o 409, a aprovação, a venda e o H2. Nos testes: nove, zero falhas; trinta e oito checks. Oito tabelas e oito FKs. Os limites estão no README. Perguntas?”

**Se travar:** demo · 409 · testes.
