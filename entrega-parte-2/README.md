# O Brechó — backend JPA/H2

Backend do Projeto Integrador de ADS da Fatec Sorocaba para o brechó da Associação Nova Geração. O sistema controla doações, triagem, estoque, clientes e vendas.

Java 17 · Spring Boot 3.5 · Spring Data JPA · H2 · Maven.

## Rodar

```powershell
cd backend-jpa
mvn clean verify
mvn spring-boot:run
```

Abra http://localhost:8081 e entre com `admin` / `Admin@12345`.
A API fica em `/api`; o health check é `GET /health`.

## Banco

O padrão é H2 em memória: cada execução recria as tabelas e roda o seed.
Console: http://localhost:8081/h2-console
JDBC URL: `jdbc:h2:mem:brecho` · usuário `sa` · senha vazia.

Para persistir em arquivo:

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=file
```

Nesse modo a URL é `jdbc:h2:file:./data/brecho`.

## Documentação

- [Backend: API, exemplos e regras](backend-jpa/README.md)
- [Diagrama e chaves estrangeiras](backend-jpa/DER.md)
- [Slides](apresentacao/index.html) · [PDF](apresentacao/O-Brecho-Parte2.pdf)
- [Coleção Postman](backend-jpa/postman/O-Brecho-JPA.postman_collection.json)

## Estrutura

```
frontend/           HTML, CSS e JavaScript
backend-jpa/        Spring Boot, JPA, H2, testes e Postman
apresentacao/       slides em HTML e PDF
```

## Equipe

Arthur Mendes Entsev, Eduardo Kioshi Yasuoka, Gustavo Henrique Oliveira da Silva e Thiago Pereira Cortez.
Parceiro: Associação Nova Geração.
Referência: [github.com/ThiagoCrtz/o-brecho](https://github.com/ThiagoCrtz/o-brecho).

Versão 1.0.0 · [github.com/gustahxn/o-brecho-backend-jpa](https://github.com/gustahxn/o-brecho-backend-jpa).
