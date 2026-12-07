# O que foi corrigido e implementado nesta versão

Base: ZIP `o-brecho-com-login.zip` (versão com login) e domínio do repositório
[ThiagoCrtz/o-brecho](https://github.com/ThiagoCrtz/o-brecho). A pasta `backend-jpa` já
tinha uma boa estrutura; esta revisão fez o projeto **compilar, testar e executar de fato**,
fechou lacunas de CRUD/validação e tornou a demonstração reproduzível.

## Correções funcionais

1. **Validação voltou a retornar mensagens por campo.**
   O `spring.mvc.problemdetails.enabled=true` interceptava `MethodArgumentNotValidException`
   antes do `@RestControllerAdvice`, devolvendo apenas `"Invalid request content."` e
   quebrando o teste (e a apresentação). A configuração foi removida e o `ApiErrors` passou
   a tratar validação, JSON inválido, UUID/enum inválido, parâmetro ausente, método não
   permitido e violação de integridade.
2. **H2 reproduzível.**
   O padrão passou de arquivo (`jdbc:h2:file:./data/brecho`, `update`) para memória
   (`jdbc:h2:mem:brecho`, `create-drop`): cada execução recria o esquema e roda o seed.
   O perfil `file` (`application-file.yml`) permanece opcional para persistência.
3. **`server.address: 127.0.0.1` removido.**
   Evita conflito entre `localhost` e IPv6 na demonstração; o README continua recomendando
   não expor a aplicação publicamente.
4. **CRUD de funcionários.**
   Foram adicionados `POST`, `PUT` e `DELETE` (arquivamento lógico) em `/api/equipe`, com
   `FuncionarioIn`, validações e a regra de **manter ao menos um administrador ativo**.
5. **Mensagens de validação em português.**
   Todos os records de entrada agora explicam o campo inválido (`erros.nome`, etc.).
6. **Seed mais completo.**
   A doação inicial tem quatro peças cobrindo `PENDENTE`, `DISPONIVEL`, `VENDIDO` e
   `DESCARTADO`, além de venda e pagamento.
7. **Testes.**
   Corrigido o teste de validação, adicionados testes de CRUD de funcionário, proteção do
   último administrador, erros de JSON/parâmetros e verificação das 8 FKs via metadados JDBC.
   Resultado: **9 testes, 0 falhas**.
8. **Smoke test real da API.**
   `scripts/smoke-test.ps1` executa 38 verificações HTTP: login/CSRF, CRUD, validação,
   doação → peça → triagem → venda → pagamento → estoque, integridade, H2 e logout.
9. **Postman.**
   A coleção ganhou as etapas de criar, editar e arquivar funcionário, além das etapas
   existentes de CRUD e relacionamento.
10. **Documentação.**
    README da raiz e do backend reescritos com execução verificada, H2, exemplos JSON,
    status HTTP, modelagem e checklist. `DER.md` foi ampliado e `ROTEIRO.md`/`CHECKLIST.md`
    foram adicionados para a apresentação.

## Decisões de domínio preservadas

- A venda é imutável (não há `PUT`/`DELETE`), pois representa um fato contábil; estorno não
  faz parte do escopo. O CRUD completo é demonstrado em categorias, clientes, funcionários,
  doações e produtos.
- Cliente e funcionário usam exclusão lógica para preservar histórico.
- Não foi criado `@ManyToMany` artificial: venda–produto usa `ItemVenda` com atributos
  próprios (preços históricos) e FK única, como justificado no `DER.md`.
- O login é administrativo único; os funcionários do H2 são referências de negócio, não
  contas com permissões individuais. Essa simplificação está documentada nos limites.

## Como validar rapidamente

```powershell
cd backend-jpa
mvn clean verify          # 9 testes
mvn spring-boot:run       # http://localhost:8081
# em outro terminal:
powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1
```
