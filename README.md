# O Brechó — ANG

Sistema de uso interno do brechó da Associação Nova Geração, desenvolvido no Projeto Integrador de Análise e Desenvolvimento de Sistemas da Fatec Sorocaba.

## Estado atual — 1 de dezembro de 2026

O layout de balcão em React/TypeScript está conectado à API Java/Spring Boot, com PostgreSQL. A entrada ativa é `frontend/src/App.tsx`; `BrechoContext`, `services/serverStore.ts` e `services/api.ts` enviam operações ao servidor. Não há login demonstrativo no fluxo ativo nem gravação operacional em localStorage.

[Monografia atual](docs/MonografiaBrecho.pdf) · [Estado e limites](docs/estado-atual.md) · [Como executar](APRESENTACAO.md) · [API](backend/API.md) · [Documentação](docs/README.md)

## Executar localmente

Requer Java 17, Maven, Node.js 22/npm e PostgreSQL. Para usar o banco Docker existente, mantenha Docker Desktop aberto.

```powershell
git clone https://github.com/ThiagoCrtz/o-brecho.git
cd o-brecho
```

Configure um `.env` privado na raiz com `DB_PASSWORD`, `BOOTSTRAP_USERNAME` e `BOOTSTRAP_PASSWORD`. Use valores próprios; o backend não tem senha padrão. A senha de bootstrap precisa ter de 12 a 72 caracteres. Em banco existente, use a senha do banco já configurada: alterar o arquivo não redefine credenciais persistidas.

```powershell
docker compose -p o-brecho -f compose.apresentacao.yml up -d
Get-Content -LiteralPath .env | ForEach-Object {
  if ($_ -match '^([A-Z_]+)=(.*)$') {
    [Environment]::SetEnvironmentVariable($matches[1], $matches[2], 'Process')
  }
}
$env:DB_URL = 'jdbc:postgresql://localhost:55432/brecho'
$env:DB_USER = 'brecho'
$env:FRONTEND_ORIGIN = 'http://localhost:5173'
cd backend
mvn spring-boot:run
```

Em outro terminal, na raiz do projeto:

```powershell
cd frontend
npm ci
npm run dev
```

Abra a URL mostrada pelo Vite, normalmente `http://localhost:5173`. Mantenha os dois terminais abertos. O proxy encaminha `/api` para `localhost:8080`. A configuração isolada da API usa porta PostgreSQL 5432 por padrão; o Compose de apresentação usa **55432**, por isso `DB_URL` é explícita.

O Spring Boot não carrega automaticamente o `.env` do Compose. As variáveis precisam estar no processo Java, como no exemplo. Uma base nova recebe somente a conta de bootstrap; categorias podem ser criadas pela API administrativa. Não há importação automática de registros antigos do navegador.

O script `iniciar.ps1` pertence ao empacotamento anterior em um único JAR. A configuração atual de segurança não libera explicitamente os arquivos estáticos; prefira os dois processos acima. Consulte também o histórico de migrações e os limites no [guia de execução](APRESENTACAO.md).

## Funcionalidades e permissões

O núcleo conecta clientes, equipe, doações, triagem, consulta de peças, vendas, recebimentos e histórico. Cadastro de categorias, movimentação de localização e auditoria possuem endpoints, mas não telas próprias no layout ativo. A API decide as permissões, mesmo que um controle permaneça visível na interface.

| Operação | Administrador | Atendente | Triagem |
|---|---|---|---|
| Consultar peças, categorias, doações e clientes | Sim | Sim | Sim |
| Cadastrar/editar clientes e receber doações | Sim | Sim | Sim |
| Aprovar, descartar e reavaliar peças | Sim | Não | Não |
| Alterar localização de peça disponível (API) | Sim | Não | Sim |
| Vender pelo preço integral | Sim | Sim | Não |
| Conceder desconto por item ou total | Sim | Não | Não |
| Consultar histórico individual com clienteId | Sim | Sim | Sim |
| Consultar caixa geral e relatórios | Sim | Não | Não |
| Arquivar cliente, cadastrar categoria e gerenciar contas | Sim | Não | Não |
| Consultar auditoria (API) | Sim | Não | Não |

Telefone e e-mail informado são exclusivos, inclusive em clientes arquivados. A venda usa transação, bloqueio das peças e `Idempotency-Key`. O sistema registra recebimentos, mas não processa pagamentos bancários, emite notas fiscais, concilia contas ou controla despesas e estornos.

## Estrutura

- `frontend/`: interface ativa e adaptador HTTP; arquivos antigos permanecem como referência.
- `backend/`: Java 17, Spring Boot, Spring Security, JDBC, PostgreSQL e Flyway; não usa JPA.
- `docs/`: monografia, requisitos, modelos, guias e evidências históricas identificadas.
- `data/`: scripts MySQL históricos, não usados pela API.

## Verificação e limites

Relatórios existentes registram 31 testes do backend (29 de integração e 2 monetários). A reconexão passou por checagem TypeScript e build. Resultados anteriores de navegador e backup não comprovam automaticamente o layout atual. Esta atualização documental não executou novamente testes nem operações de gravação.

O fluxo completo da reconexão precisa ser repetido para nova evidência ponta a ponta. O filtro de data final do caixa usa comparação textual de timestamps; a API possui tratamento inclusivo em America/Sao_Paulo. O histórico local de Flyway registra uma V3 de preparação anterior, enquanto as fontes atuais contêm V1 e V2; não remova registros de migração para contornar essa diferença. Hospedagem pública e aceite da ANG são etapas distintas da implementação.

## Equipe

Arthur Mendes Entsev, Eduardo Kioshi Yasuoka, Gustavo Henrique Oliveira da Silva e Thiago Pereira Cortez. Parceiro: Associação Nova Geração. Evolução do [projeto original ANG](https://github.com/arthurlynow098/ANG), com créditos e fontes acadêmicas preservados.

## Entrega Parte 2 — Backend JPA/H2

A versão validada da disciplina está em [entrega-parte-2/README.md](entrega-parte-2/README.md). Inclui backend Spring Boot/JPA/H2, frontend de demonstração, DER, testes, Postman e apresentação.
