# O Brechó — ANG | Backend JPA/H2

Backend acadêmico do Projeto Integrador de ADS da Fatec Sorocaba para o brechó da
**Associação Nova Geração (ANG)**. O sistema controla doações, triagem, estoque,
clientes, funcionários e vendas. Esta versão preserva o domínio do projeto
[O-Brechó](https://github.com/ThiagoCrtz/o-brecho) e troca a persistência JDBC/PostgreSQL
por **Spring Data JPA + H2**, com foco nos requisitos da disciplina de Java/Spring Boot.

## Início rápido

**Requisitos:** JDK 17 ou superior (verificado com JDK 21) e Maven 3.6.3+.
Não é necessário Node.js, Docker, PostgreSQL ou arquivo `.env`.

```powershell
cd backend-jpa
mvn clean verify
mvn spring-boot:run
```

Abra **http://localhost:8081/** e entre com:

- usuário: `admin`
- senha: `Admin@12345`

O frontend em HTML/CSS/JavaScript é servido pelo próprio Spring Boot e consome a API real.
A API fica em `http://localhost:8081/api`; o health check é `GET /health`.

## O que está implementado

- Aplicação Spring Boot 3.5 executável, com camadas Controller → Service → Repository.
- CRUD de categorias, clientes, doações, produtos e funcionários (exclusão lógica quando
  o histórico precisa ser preservado).
- Vendas com item, pagamento, baixa de estoque e cálculo do total na mesma transação.
- Relacionamentos JPA reais: `@ManyToOne`, `@OneToMany` e `@OneToOne`, com chaves
  estrangeiras, lado proprietário e consultas relacionais por endpoint.
- DTOs de entrada/saída, Mapper explícito, Bean Validation com mensagens em português e
  erros no formato `application/problem+json` (RFC 7807).
- Seeding reproduzível com funcionários, categorias, cliente, doação, peças em todos os
  status, venda e pagamento.
- H2 em memória por padrão (reinicia a demonstração a cada execução) e profile opcional
  para persistência em arquivo.
- Login administrativo com sessão, cookie HttpOnly/SameSite Strict e proteção CSRF.
- 9 testes de integração automatizados e um smoke test de 38 verificações.

## Documentação

- [Backend: execução, API, exemplos JSON e modelagem](backend-jpa/README.md)
- [Diagrama de entidades, chaves estrangeiras e consultas H2](backend-jpa/DER.md)
- [Roteiro de demonstração e perguntas de defesa](backend-jpa/ROTEIRO.md)
- [Checklist de avaliação](backend-jpa/CHECKLIST.md)
- [Slides da apresentação](apresentacao/index.html) · [cola por pessoa (PDF)](apresentacao/COLA-APRESENTACAO.pdf) · [falas](apresentacao/FALAS.md) · [guia operacional](apresentacao/ROTEIRO.md) · [PDF dos slides](apresentacao/O-Brecho-Parte2.pdf)
- [Coleção Postman](backend-jpa/postman/O-Brecho-JPA.postman_collection.json)
- [Smoke test automatizado](backend-jpa/scripts/smoke-test.ps1)

## Estrutura

```text
frontend/                 HTML, CSS e JavaScript sem dependências externas
backend-jpa/              Spring Boot, JPA, H2, testes, Postman e documentação
  src/main/java/.../domain        entidades JPA e enums
  src/main/java/.../repository    interfaces JpaRepository
  src/main/java/.../service       regras de negócio e transações
  src/main/java/.../controller    endpoints REST
  src/main/java/.../dto           records de entrada/saída + validações
  src/main/java/.../mapper        conversão entidade ↔ DTO
  src/main/java/.../config        segurança e seeding
  src/main/java/.../error         tratamento de erros
  src/test/java                   testes de integração
README.md
```

## Participantes

Arthur Mendes Entsev, Eduardo Kioshi Yasuoka, Gustavo Henrique Oliveira da Silva e
Thiago Pereira Cortez. Parceiro: Associação Nova Geração.
Referência de domínio: [github.com/ThiagoCrtz/o-brecho](https://github.com/ThiagoCrtz/o-brecho).

Versão desta entrega: **1.0.0**. Preencha o commit/branch avaliado após publicar esta
pasta no GitHub.
