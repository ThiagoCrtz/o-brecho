# DER — O Brechó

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

| Relação | Cardinalidade | FK |
|---|---|---|
| Funcionário → doação | 1:N | `doacoes.recebida_por_id` |
| Doação → peça | 1:N | `produtos.doacao_id` |
| Categoria → peça | 1:N opcional | `produtos.categoria_id` |
| Cliente → venda | 1:N | `vendas.cliente_id` |
| Funcionário → venda | 1:N | `vendas.funcionario_id` |
| Venda → item | 1:N | `itens_venda.venda_id` |
| Produto → item | 1:0..1 | `itens_venda.produto_id` (UNIQUE) |
| Venda → pagamento | 1:1 | `pagamentos.venda_id` (UNIQUE) |

A FK fica sempre no lado N ou no lado que possui a relação. `Doacao.produtos`, `Venda.itens` e `Venda.pagamento` são os lados inversos (`mappedBy`).

Não usei `@ManyToMany` entre venda e produto. Cada peça é única, é vendida no máximo uma vez e o item precisa guardar o preço da época. Por isso `ItemVenda` é uma entidade associativa com `precoOriginal` e `precoUnitario`; o `UNIQUE` em `produto_id` reforça a regra no banco. O mesmo vale para o pagamento: um por venda, com `venda_id` único.

As respostas usam DTOs. Nenhuma entidade é serializada, então não há ciclo `Venda → ItemVenda → Venda`.

## Consultas no H2

Console: `http://localhost:8081/h2-console` · `jdbc:h2:mem:brecho` · `sa` · senha vazia.

```sql
SELECT TABLE_NAME, CONSTRAINT_NAME, CONSTRAINT_TYPE
FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = 'PUBLIC'
ORDER BY TABLE_NAME, CONSTRAINT_TYPE;

SELECT P.NOME, P.STATUS, D.ORIGEM, C.NOME AS CATEGORIA
FROM PRODUTOS P
JOIN DOACOES D ON P.DOACAO_ID = D.ID
LEFT JOIN CATEGORIAS C ON P.CATEGORIA_ID = C.ID;
```

O teste `esquemaTemTabelasEForeignKeys` também confere as 8 FKs via metadados JDBC.
