# Diagrama de entidades e relacionamentos — O Brechó

Modelo implementado com **Spring Data JPA/Hibernate** e validado no H2. As tabelas são
criadas a partir das anotações das entidades; os nomes de tabela/coluna estão explícitos
em `@Table`/`@JoinColumn`.

## Diagrama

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

    FUNCIONARIOS {
        UUID id PK
        string nome
        string perfil
        boolean ativo
    }
    CATEGORIAS {
        UUID id PK
        string nome UK
        string descricao
    }
    CLIENTES {
        UUID id PK
        string nome
        string telefone UK
        string email UK
        boolean ativo
    }
    DOACOES {
        UUID id PK
        UUID recebida_por_id FK
        string origem
        timestamp recebida_em
    }
    PRODUTOS {
        UUID id PK
        UUID doacao_id FK
        UUID categoria_id FK
        string nome
        string status
        decimal preco
    }
    VENDAS {
        UUID id PK
        UUID cliente_id FK
        UUID funcionario_id FK
        decimal total
        timestamp criada_em
    }
    ITENS_VENDA {
        UUID id PK
        UUID venda_id FK
        UUID produto_id FK, UK
        decimal preco_original
        decimal preco_unitario
    }
    PAGAMENTOS {
        UUID id PK
        UUID venda_id FK, UK
        string metodo
        decimal valor
        timestamp pago_em
    }
```

## Cardinalidades, lados proprietários e FKs

| Associação | Cardinalidade | Lado proprietário | Chave estrangeira / regra |
|---|---|---|---|
| Funcionário → doação | 1:N | `Doacao.recebidaPor` (`@ManyToOne`) | `doacoes.recebida_por_id`, obrigatória |
| Doação → produto | 1:N | `Produto.doacao` (`@ManyToOne`) | `produtos.doacao_id`, obrigatória; `Doacao.produtos` é o lado inverso (`mappedBy`) |
| Categoria → produto | 1:N opcional | `Produto.categoria` (`@ManyToOne`) | `produtos.categoria_id`, opcional até a aprovação |
| Cliente → venda | 1:N | `Venda.cliente` (`@ManyToOne`) | `vendas.cliente_id`, obrigatória |
| Funcionário → venda | 1:N | `Venda.funcionario` (`@ManyToOne`) | `vendas.funcionario_id`, obrigatória |
| Venda → item | 1:N | `ItemVenda.venda` (`@ManyToOne`) | `itens_venda.venda_id`, obrigatória; `Venda.itens` é inverso |
| Produto → item | 1:0..1 | `ItemVenda.produto` (`@OneToOne`) | `itens_venda.produto_id`, obrigatória e **UNIQUE** |
| Venda → pagamento | 1:1 | `Pagamento.venda` (`@OneToOne`) | `pagamentos.venda_id`, obrigatória e **UNIQUE**; `Venda.pagamento` é inverso |

## Justificativas

**Onde ficam as chaves estrangeiras?** Sempre no lado “muitos” ou no lado que possui a
relação: `produtos` guarda `doacao_id` e `categoria_id`; `vendas` guarda `cliente_id` e
`funcionario_id`; `itens_venda` guarda `venda_id` e `produto_id`; `pagamentos` guarda
`venda_id`. As coleções `Doacao.produtos`, `Venda.itens` e `Venda.pagamento` são apenas
navegação inversa (`mappedBy`), sem coluna própria.

**Por que `ItemVenda` e não `@ManyToMany`?** Cada peça do brechó é única: ela pode ser
vendida no máximo uma vez e precisa guardar o preço praticado no momento da venda. Uma
tabela de junção simples (`venda_produto`) não teria esses atributos e permitiria a mesma
peça em várias vendas. `ItemVenda` é uma entidade associativa com `precoOriginal` e
`precoUnitario`; a FK única em `produto_id` reforça a regra no banco. Não foi criado
`@ManyToMany` apenas para cumprir lista.

**Por que `@OneToOne` em pagamento?** No domínio do projeto cada venda tem um pagamento
consolidado. A FK `pagamentos.venda_id` é única, e `Venda.pagamento` usa `mappedBy`. Venda,
itens, pagamento e baixa de estoque são gravados na mesma transação.

**Por que `@OneToMany` em doação?** Uma doação pode conter várias peças, mas cada peça
pertence a exatamente uma doação. O lado proprietário é `Produto.doacao`; a coleção em
`Doacao` existe para navegação e para retornar `produtos` no DTO de doação.

**Por que não serializar entidades?** As relações bidirecionais criariam ciclos
(`Venda → ItemVenda → Venda`) e exporiam o modelo interno. As respostas usam records
(`VendaOut`, `ItemOut`, `ProdutoOut`, etc.) que carregam apenas IDs e dados necessários.

## Regras de integridade no banco/aplicação

- `produtos.status` é um enum persistido como texto (`PENDENTE`, `DISPONIVEL`,
  `DESCARTADO`, `VENDIDO`).
- `itens_venda.produto_id` é UNIQUE: uma peça não pode estar em dois itens.
- `pagamentos.venda_id` é UNIQUE: no máximo um pagamento por venda.
- Exclusões de categoria/doação/produto com vínculos são bloqueadas no service (409);
  cliente e funcionário usam arquivamento lógico (`ativo = false`) para preservar histórico.
- `Doacao` e `Venda` não têm cascade de exclusão a partir de cliente/categoria; isso evita
  perda de histórico. A venda usa cascade apenas para seus itens e pagamento, criados juntos.

## Inspeção no H2

Console: `http://localhost:8081/h2-console`
(driver `org.h2.Driver`, URL `jdbc:h2:mem:brecho`, usuário `sa`, senha vazia).

```sql
-- Tabelas e restrições (PK, FK, UNIQUE)
SELECT TABLE_NAME, CONSTRAINT_NAME, CONSTRAINT_TYPE
FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = 'PUBLIC'
ORDER BY TABLE_NAME, CONSTRAINT_TYPE;

-- Doação -> peças -> categoria (relacionamentos)
SELECT P.ID, P.NOME, P.STATUS, D.ORIGEM, C.NOME AS CATEGORIA
FROM PRODUTOS P
JOIN DOACOES D ON P.DOACAO_ID = D.ID
LEFT JOIN CATEGORIAS C ON P.CATEGORIA_ID = C.ID;

-- Venda -> itens -> pagamento
SELECT V.ID, V.TOTAL, I.PRODUTO_ID, I.PRECO_UNITARIO, P.METODO, P.VALOR
FROM VENDAS V
JOIN ITENS_VENDA I ON I.VENDA_ID = V.ID
JOIN PAGAMENTOS P ON P.VENDA_ID = V.ID;

-- Funcionário -> doações recebidas
SELECT F.NOME, COUNT(D.ID) AS DOACOES
FROM FUNCIONARIOS F
LEFT JOIN DOACOES D ON D.RECEBIDA_POR_ID = F.ID
GROUP BY F.ID, F.NOME;
```

O teste `esquemaTemTabelasEForeignKeys` valida automaticamente as 8 FKs via metadados JDBC.
