# DER do PostgreSQL atual

Fonte: migrações em `backend/src/main/resources/db/migration`. Há oito tabelas do núcleo e quatro de suporte, além do histórico técnico mantido pelo Flyway. Não existe tabela TRIAGEM.

```mermaid
erDiagram
    customer ||--o{ sale : compra
    staff ||--o{ sale : registra
    staff ||--o{ donation : recebe
    donation ||--o{ product : origina
    category |o--o{ product : classifica
    sale ||--o{ sale_item : contem
    product ||--o| sale_item : vendido_em
    sale ||--o| payment : recebe
    staff ||--o{ auth_session : autentica
    staff ||--o{ audit_event : realiza
```

As cardinalidades representam garantias do SQL. O serviço exige 1..100 peças na doação, ao menos um item na venda e cria o recebimento junto com a venda; o banco não exige esses mínimos do registro pai.

| Relação | Chave estrangeira e restrição |
|---|---|
| Doação / funcionário | donation.received_by → staff.id |
| Peça / doação | product.donation_id → donation.id, obrigatória |
| Peça / categoria | product.category_id → category.id, admite NULL na triagem |
| Venda / cliente e vendedor | sale.customer_id → customer.id; sale.staff_id → staff.id |
| Item / venda e peça | PK (sale_id, product_id), ambas FKs; product_id também UNIQUE |
| Recebimento / venda | payment.sale_id é PK e FK; no máximo um por venda |
| Sessão / funcionário | auth_session.staff_id → staff.id |
| Auditoria / autor | audit_event.actor_id → staff.id; entity_id não é uma FK genérica |

`login_bucket` limita tentativas inclusive para contas inexistentes; não tem FK de funcionário. `management_lock` contém a linha de coordenação administrativa.

## Regras

Peças começam PENDENTE; administrador aprova para DISPONIVEL ou descarta para DESCARTADO. Reavaliar devolve descartada para PENDENTE. Venda muda para VENDIDO. Não há estorno implementado.

V1 estabelece chaves, verificações monetárias e unicidade de peça vendida. V2 impõe telefone único pelos dígitos e e-mail único por lower(btrim(email)), exceto vazio, incluindo arquivados. O serviço garante igualdade entre total, itens rateados e recebimento; esses totais cruzados não são CHECKs do SQL.

[Dicionário completo](dicionario-de-dados.md) · [Monografia](../MonografiaBrecho.pdf). Os scripts MySQL de data/ são históricos.
