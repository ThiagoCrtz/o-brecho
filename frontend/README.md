# Frontend conectado à API

React 18, TypeScript e Vite 6. Execute `npm ci` e `npm run dev` nesta pasta, com a API aberta em localhost:8080 e PostgreSQL configurado conforme o [guia](../APRESENTACAO.md). Abra a URL informada pelo Vite (5173 por padrão).

`vite.config.ts` configura proxy /api para localhost:8080 em dev e preview. Não lê API_PROXY_TARGET. `npm run build` gera dist; `npm run preview` apresenta o build e também precisa da API. `npm run typecheck` verifica tipos.

## Dados e sessão

App.tsx usa BrechoProvider e views. BrechoContext envia alterações e somente confirma salvamento após sucesso HTTP. serverStore.ts reúne páginas e converte UUIDs para chaves temporárias compatíveis com o layout; requisições usam os UUIDs originais. api.ts mantém token em memória e trata erros. Atualizar a página exige novo login.

Não use as antigas contas `admin`, `atendente` ou `clara` com senha de demonstração: o acesso ativo é o cadastro do backend. Arquivos mockData, repositories e serviços antigos continuam no histórico do projeto, mas não fornecem os dados operacionais da entrada ativa.

Na venda, a chave e o corpo ficam preservados para repetição após resposta incerta; confirme a mesma venda novamente. Recarregar ou sair perde esse estado. Não existe botão dedicado “Reenviar a mesma venda” nesta versão.

## Escopo

Clientes, equipe, doações, triagem, consultas e vendas estão conectados. Cadastro de categorias, movimentação e auditoria só possuem acesso pela API. As permissões efetivas estão no [backend](../backend/README.md). Confira também os [limites do filtro de datas, paginação e evidências](../docs/estado-atual.md).
