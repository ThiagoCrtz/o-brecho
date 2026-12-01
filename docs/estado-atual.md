# Estado atual — 1 de dezembro de 2026

A interface ativa preserva o layout antigo e utiliza a API com persistência PostgreSQL. O código começa em `frontend/src/App.tsx`; `IntegratedApp.tsx` e os serviços de demonstração não são a entrada ativa.

## Componentes

| Componente | Responsabilidade |
|---|---|
| React / BrechoContext | Telas, comandos e feedback após resposta da API |
| serverStore.ts | Campos inglês/português, páginas de até 100 registros e associação temporária número/UUID |
| api.ts | Requisições relativas /api, Bearer em memória, erros e expiração |
| Spring Boot / JDBC | Autorização, validação, transações e SQL |
| PostgreSQL / Flyway | Dados compartilhados, chaves e contatos exclusivos |

## Acesso efetivo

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

## Cobertura da interface

Conectados: login/logout, clientes, equipe, doações, aprovação/descarte/reavaliação, consulta de estoque, venda e histórico individual. O caixa calcula totais sobre vendas carregadas. Somente API: criação de categoria, alteração posterior de localização, consulta de auditoria e relatório agregado por categoria.

Triagem não é uma tabela: utiliza `product.status`, `product.notes`, `product.donation_id` e auditoria. IDs numéricos da interface são temporários; alterações usam UUIDs do servidor. Dados antigos de localStorage não são importados.

## Evidências e pendências

- Relatórios anteriores: 31 testes de backend aprovados. Não repetidos nesta atualização documental.
- Reconexão: checagem de tipos e build concluídos em 1 dez. 2026; repetir o percurso completo para evidência atual.
- Testes antigos do protótipo, capturas e roteiros da outra interface são históricos.
- Datas: API usa dias inclusivos em America/Sao_Paulo; tela de caixa ainda compara timestamps a datas textuais e pode excluir o último dia.
- Listas são reunidas em memória; vendas usam janela de nove anos. Rever para grandes volumes.
- Resposta incerta de venda: repetir a mesma operação conserva corpo/chave em memória; recarregar ou sair perde essa recuperação.
- Banco local registrou V3; fontes contêm V1/V2. Reconciliar o histórico antes de reproduzir essa base. Não apagar histórico ou volume.
- Aceite da ANG, acessibilidade com usuários, carga e hospedagem pública não foram concluídos.

Veja [execução](../APRESENTACAO.md), [modelo de dados](der/DER.md), [classes](arquitetura/diagrama-classes.md) e [monografia atual](MonografiaBrecho.pdf).
