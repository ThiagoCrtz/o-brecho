# Frontend integrado

React, TypeScript e Vite. A entrada App.tsx utiliza IntegratedApp.tsx e services/api.ts.
As operações usam a API Java e UUIDs, sem gravação operacional no localStorage.
O token Bearer permanece em memória; recarregar a página exige novo login.

## Apresentação

Execute iniciar.ps1 na raiz do projeto e abra http://localhost:8080.
O script compila a interface e inclui a distribuição no JAR do Spring Boot.
As telas e as requisições usam a mesma origem.

## Desenvolvimento separado

Na pasta frontend, execute npm ci e npm run dev.
O Vite usa a porta 5173 e encaminha /api para http://127.0.0.1:8080.
Defina API_PROXY_TARGET no ambiente antes de iniciar o Vite para usar outra API.
Não coloque senhas ou tokens na configuração do frontend.

Para conferir: npm run typecheck e npm run build.
npm run preview serve o build localmente; o backend deve continuar em execução.
Para entrega, prefira o JAR construído por iniciar.ps1.

## Telas

Login, início, recebimento/triagem, estoque/localização, clientes e histórico,
venda/recebimento/comprovante, caixa/relatórios, categorias, equipe e auditoria.
Administrador decide triagem, concede desconto e consulta caixa.
Atendente vende pelo preço integral; triagem pode mover peças disponíveis.

Arquivamento de cliente preserva o histórico. Contatos duplicados são recusados pelo servidor.
Listas possuem paginação. Erros são apresentados sem confirmar gravações que falharam.
Quando a resposta da venda é perdida, o reenvio usa o mesmo corpo e Idempotency-Key.
Mantenha a tela aberta até confirmar o resultado.

## Histórico do código

As pastas antigas de contexto, modelos, repositórios e views preservam o protótipo anterior,
mas não são utilizadas pela entrada atual. Os testes legados não validam a integração.
Consulte ../VALIDACAO-INTEGRADA.md para os resultados e ../APRESENTACAO.md para execução.
