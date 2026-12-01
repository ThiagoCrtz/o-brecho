# Requisitos e estado de implementação

Os requisitos descrevem capacidades da API. A disponibilidade no site é especificada no [estado atual](../estado-atual.md); não se deve atribuir à interface todos os endpoints.

## Requisitos funcionais

| ID | Função | Regra implementada |
|---|---|---|
| RF01 | Gerenciar clientes | Cadastrar, consultar, editar e arquivar. Telefone e e-mail informado exclusivos, inclusive entre arquivados. Arquivamento administrativo preserva histórico. |
| RF02 | Consultar histórico | Consultar vendas de um cliente por período, com paginação e detalhamento das peças e dos valores. Acesso pelos três perfis. |
| RF03 | Gerenciar equipe | Administrador cria contas, altera perfil/situação e redefine senha. Alterações revogam sessões. Não pode remover seu próprio acesso administrativo. |
| RF04 | Receber doações | Registrar origem, observações e peças. Servidor gera UUID, data e autoria. Peças nascem pendentes e vinculadas à doação. |
| RF05 | Avaliar triagem | Administrador aprova, descarta ou reavalia. Aprovação exige categoria, preço positivo e localização; descarte e reavaliação exigem justificativa. |
| RF06 | Organizar peças | Consultar peças por situação e cadastrar categorias como administrador. Administrador e triagem alteram localização de peças disponíveis. |
| RF07 | Registrar venda | Administrador e atendente vendem. Descontos por item ou total exigem administrador. Venda, itens, recebimento e baixa formam uma transação. |
| RF08 | Consultar caixa e relatórios | Administrador consulta movimento geral e receitas por período, meio de recebimento e categoria, com datas inclusivas em America/Sao_Paulo. |
| RF09 | Controlar sessões | Autenticar conta ativa, emitir token opaco por oito horas, consultar a conta e encerrar sessão. Limitar tentativas de login. |
| RF10 | Consultar auditoria | Administrador consulta eventos com autor, ação, registro, data e detalhe. |

## Requisitos não funcionais e evidências

| ID | Atributo | Critério e situação |
|---|---|---|
| RNF01 | Autenticação | Senhas BCrypt com custo 12; token opaco com validade de oito horas e hash persistido. Testes históricos do backend e login conectado. |
| RNF02 | Autorização | Negar no servidor operações incompatíveis com o perfil. Matriz implementada no servidor; relatórios anteriores de testes da API. |
| RNF03 | Desempenho | Paginação até 100 registros por requisição. Meta proposta para ambiente futuro: 95% das consultas em até 2 s com cinco operadores; não há medição de carga da versão integrada. |
| RNF04 | Usabilidade | Linguagem de balcão, ações visíveis e mensagens de erro. Fluxo implementado; facilidade de uso ainda não medida com operadores. |
| RNF05 | Persistência | Dados compartilhados no PostgreSQL e volume persistente. Sessão do navegador não substitui o banco. |
| RNF06 | Integridade | Transações, chaves, restrições únicas e bloqueios. Testes de falha, concorrência e reenvio. |
| RNF07 | Recuperação | Ensaio anterior de restauração relatado em documentação; não repetido nesta revisão. Automatização e retenção institucional são decisões operacionais. |
| RNF08 | Compatibilidade | Há ensaio histórico em Chrome 158/Windows com a interface anterior; compatibilidade da reconexão não foi reavaliada. |
| RNF09 | Responsividade e acessibilidade | Controles nativos, rótulos e navegação por teclado no código. Ensaio móvel anterior não comprova a versão atual. |
| RNF10 | Manutenibilidade | Camadas, contratos HTTP, migrações e testes versionados. Checagem TypeScript e build concluídos; reprodução limpa integral não repetida. |

## Estado dos requisitos no código atual

| Requisito | Implementação e acesso |
|---|---|
| RF01 Clientes | Cadastro, edição e arquivamento conectados à API; exclusividade no servidor. Arquivados podem permanecer nas listas, mas a API impede nova compra. |
| RF02 Histórico | Consulta individual conectada com filtro clienteId. Adaptador carrega janela de nove anos; não há seleção de páginas no layout. |
| RF03 Equipe | Cadastro, edição, desativação e redefinição de senha conectados; servidor exige administrador. |
| RF04 Doações | Formulário conectado; uma peça por envio. Endpoint admite até 100. |
| RF05 Triagem | Aprovação, descarte e reavaliação conectados; administrador obrigatório. Reavaliação envia texto padronizado. |
| RF06 Peças e categorias | Consulta conectada. Cadastro de categoria e alteração posterior de localização disponíveis somente na API. |
| RF07 Venda | Envio conectado; cliente, itens, recebimento e estoque transacionais; chave de repetição em memória. |
| RF08 Caixa e relatórios | Caixa conectado às vendas carregadas; agregação por meio na tela. Relatório por categoria e intervalo normalizado são recursos da API. |
| RF09 Sessões | Login, token em memória e logout conectados. Recarregar exige login. |
| RF10 Auditoria | Eventos registrados e endpoint administrativo disponível; sem tela na entrada ativa. |
