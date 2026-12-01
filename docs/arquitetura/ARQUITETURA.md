# Arquitetura atual

```mermaid
flowchart TD
  UI[App.tsx e views] --> C[BrechoContext]
  C --> A[serverStore e api.ts]
  A -->|JSON e Bearer via proxy /api| W[Controladores Spring]
  W --> S[Serviços de aplicação]
  S --> D[Domínio: Actor, Product, Pricing]
  S --> P[Portas de repositório]
  P --> J[Implementações JDBC]
  J --> DB[(PostgreSQL)]
```

A API é uma aplicação única em camadas, sem JPA ou microsserviços. Controllers tratam HTTP e Bean Validation; services coordenam regras e transações; portas abstraem persistência; JDBC executa SQL parametrizado.

A interface conserva tipos numéricos por compatibilidade, mas serverStore associa cada chave temporária ao UUID original. Os registros vêm do servidor, não de localStorage. O token é opaco e fica em memória; o banco armazena seu hash. Sair ou recarregar exige novo login.

Vite roda normalmente em 5173 e encaminha /api para 8080. PostgreSQL do Compose de apresentação usa 55432. Veja [execução](../../APRESENTACAO.md), [classes](diagrama-classes.md) e [DER](../der/DER.md).
