# Dicionário físico — PostgreSQL

Extraído da migração V1; V2 adiciona os índices únicos de contatos. Só product.category_id admite NULL. Tipos Java/TypeScript não substituem as restrições SQL.

## staff

| Coluna | Tipo | Restrição |
|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` |
| `name` | `VARCHAR(120)` | `NOT NULL` |
| `username` | `VARCHAR(60)` | `NOT NULL UNIQUE` |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` |
| `role` | `VARCHAR(20)` | `NOT NULL CHECK (role IN ('ADMINISTRADOR','ATENDENTE','TRIAGEM'))` |
| `phone` | `VARCHAR(25)` | `NOT NULL` |
| `active` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` |


## auth_session

| Coluna | Tipo | Restrição |
|---|---|---|
| `token_hash` | `VARCHAR(64)` | `PRIMARY KEY` |
| `staff_id` | `UUID` | `NOT NULL REFERENCES staff(id)` |
| `expires_at` | `TIMESTAMP WITH TIME ZONE` | `NOT NULL` |


## login_bucket

| Coluna | Tipo | Restrição |
|---|---|---|
| `bucket_key` | `VARCHAR(64)` | `PRIMARY KEY` |
| `attempts` | `INTEGER` | `NOT NULL` |
| `expires_at` | `TIMESTAMP WITH TIME ZONE` | `NOT NULL` |


## category

| Coluna | Tipo | Restrição |
|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` |
| `name` | `VARCHAR(120)` | `NOT NULL UNIQUE` |
| `description` | `VARCHAR(500)` | `NOT NULL` |


## customer

| Coluna | Tipo | Restrição |
|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` |
| `name` | `VARCHAR(120)` | `NOT NULL` |
| `phone` | `VARCHAR(25)` | `NOT NULL` |
| `email` | `VARCHAR(254)` | `NOT NULL` |
| `notes` | `VARCHAR(1000)` | `NOT NULL` |
| `active` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` |


## donation

| Coluna | Tipo | Restrição |
|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` |
| `origin` | `VARCHAR(160)` | `NOT NULL` |
| `notes` | `VARCHAR(1000)` | `NOT NULL` |
| `received_at` | `TIMESTAMP WITH TIME ZONE` | `NOT NULL` |
| `received_by` | `UUID` | `NOT NULL REFERENCES staff(id)` |


## product

| Coluna | Tipo | Restrição |
|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` |
| `donation_id` | `UUID` | `NOT NULL REFERENCES donation(id)` |
| `name` | `VARCHAR(120)` | `NOT NULL` |
| `description` | `VARCHAR(1000)` | `NOT NULL` |
| `size` | `VARCHAR(30)` | `NOT NULL` |
| `brand` | `VARCHAR(80)` | `NOT NULL` |
| `condition` | `VARCHAR(30)` | `NOT NULL` |
| `category_id` | `UUID` | `REFERENCES category(id)` |
| `price` | `NUMERIC(12,2)` | `NOT NULL DEFAULT 0 CHECK (price >= 0)` |
| `status` | `VARCHAR(20)` | `NOT NULL CHECK (status IN ('PENDENTE','DISPONIVEL','DESCARTADO','VENDIDO'))` |
| `location` | `VARCHAR(120)` | `NOT NULL` |
| `notes` | `VARCHAR(1000)` | `NOT NULL` |

Restrição da tabela: `CHECK (status NOT IN ('DISPONIVEL','VENDIDO') OR (category_id IS NOT NULL AND price > 0))`.

## sale

| Coluna | Tipo | Restrição |
|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` |
| `customer_id` | `UUID` | `NOT NULL REFERENCES customer(id)` |
| `staff_id` | `UUID` | `NOT NULL REFERENCES staff(id)` |
| `created_at` | `TIMESTAMP WITH TIME ZONE` | `NOT NULL` |
| `total` | `NUMERIC(12,2)` | `NOT NULL CHECK (total > 0)` |
| `request_key` | `UUID` | `NOT NULL UNIQUE` |
| `request_hash` | `VARCHAR(64)` | `NOT NULL` |


## sale_item

| Coluna | Tipo | Restrição |
|---|---|---|
| `sale_id` | `UUID` | `NOT NULL REFERENCES sale(id)` |
| `product_id` | `UUID` | `NOT NULL UNIQUE REFERENCES product(id)` |
| `original_price` | `NUMERIC(12,2)` | `NOT NULL CHECK (original_price > 0)` |
| `unit_price` | `NUMERIC(12,2)` | `NOT NULL CHECK (unit_price >= 0 AND unit_price <= original_price)` |

Restrição da tabela: `PRIMARY KEY(sale_id, product_id)`.

## payment

| Coluna | Tipo | Restrição |
|---|---|---|
| `sale_id` | `UUID` | `PRIMARY KEY REFERENCES sale(id)` |
| `method` | `VARCHAR(12)` | `NOT NULL CHECK(method IN ('PIX','DINHEIRO','CARTAO'))` |
| `amount` | `NUMERIC(12,2)` | `NOT NULL CHECK(amount > 0)` |
| `paid_at` | `TIMESTAMP WITH TIME ZONE` | `NOT NULL` |


## audit_event

| Coluna | Tipo | Restrição |
|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` |
| `actor_id` | `UUID` | `NOT NULL REFERENCES staff(id)` |
| `action` | `VARCHAR(40)` | `NOT NULL` |
| `entity_id` | `UUID` | `NOT NULL` |
| `occurred_at` | `TIMESTAMP WITH TIME ZONE` | `NOT NULL` |
| `detail` | `VARCHAR(1000)` | `NOT NULL` |


## management_lock

| Coluna | Tipo | Restrição |
|---|---|---|
| `id` | `INTEGER` | `PRIMARY KEY CHECK(id=1)` |


## V2 e regras complementares

Telefone: UNIQUE sobre regexp_replace(phone, dígitos). E-mail: UNIQUE sobre lower(btrim(email)), onde btrim(email) não é vazio. Incluem clientes arquivados.

Uma venda exige itens e recebimento pela transação do serviço. Valores cruzados entre sale, sale_item e payment não são somados por restrição do banco. flyway_schema_history é uma tabela técnica mantida pelo Flyway.
