# Casos de uso atuais

A matriz descreve autorização da API; alguns recursos não possuem tela ativa. Consulte [cobertura e limites](../estado-atual.md).

## UC01 Gerenciar clientes

| Campo | Descrição |
|---|---|
| Requisito | RF01 |
| Atores | Administrador, atendente e triagem; arquivamento somente administrativo. |
| Pré-condição | Conta autenticada. |
| Fluxo | Consultar cadastros e contatos; preencher nome, telefone, e-mail opcional e observações; enviar cadastro ou edição; validar e persistir; registrar auditoria. |
| Alternativas | Contato repetido retorna 409. Cliente arquivado não pode comprar. Arquivar preserva suas vendas. |
| Resultado | Cliente criado, atualizado ou arquivado sem apagar histórico. |
| Rotas | POST /api/clientes; PUT /api/clientes/{id}; POST /api/clientes/{id}/arquivar. |

## UC02 Consultar histórico

| Campo | Descrição |
|---|---|
| Requisito | RF02 |
| Atores | Administrador, atendente e triagem. |
| Pré-condição | Conta autenticada e cliente selecionado. |
| Fluxo | Selecionar o cliente na interface; consultar vendas com clienteId; conferir peças e valores. A API admite período e paginação; o adaptador reúne as páginas em memória. |
| Alternativas | Período inválido é rejeitado. Cliente sem compras retorna lista vazia. Cliente arquivado conserva o histórico. |
| Resultado | Consulta sem alteração dos dados. |
| Rotas | GET /api/vendas?clienteId=UUID; GET /api/vendas/{id}. |

## UC03 Gerenciar equipe

| Campo | Descrição |
|---|---|
| Requisito | RF03 |
| Atores | Administrador. |
| Pré-condição | Conta administrativa ativa. |
| Fluxo | Cadastrar pessoa com usuário e senha inicial; definir perfil; editar situação quando necessário; redefinir senha em operação específica. |
| Alternativas | Usuário duplicado é recusado. Não é permitido retirar o próprio perfil administrativo ou desativar a própria conta. Alterações revogam sessões. |
| Resultado | Conta criada ou alterada; acessos antigos revogados nas alterações previstas. |
| Rotas | GET/POST /api/equipe; PUT /api/equipe/{id}; POST /api/equipe/{id}/senha. |

## UC04 Receber doação

| Campo | Descrição |
|---|---|
| Requisito | RF04 |
| Atores | Administrador, atendente e triagem. |
| Pré-condição | Conta autenticada e informações da entrada. |
| Fluxo | Informar origem e observações; descrever a peça; enviar; servidor gera data, autoria e identificadores; gravar doação e peça pendente. |
| Alternativas | Dados inválidos impedem o registro. A API aceita até 100 peças por doação; a tela atual registra uma peça por envio. Não há aprovação automática. |
| Resultado | Peça vinculada à doação e aguardando avaliação. |
| Rotas | POST /api/doacoes. |

## UC05 Avaliar triagem

| Campo | Descrição |
|---|---|
| Requisito | RF05 |
| Atores | Administrador. |
| Pré-condição | Peça pendente para aprovar/descartar ou descartada para reavaliar. |
| Fluxo | Consultar a peça; avaliar suas características; informar categoria, preço e localização; confirmar aprovação; atualizar situação e auditoria. |
| Alternativas | Descartar e reavaliar exigem justificativa. Perfil não autorizado recebe 403. Estado incompatível recebe 409. |
| Resultado | Peça disponível, descartada ou devolvida à avaliação. |
| Rotas | POST /api/triagens/{id}/aprovar, /descartar ou /reavaliar. |

## UC06 Organizar e consultar peças

| Campo | Descrição |
|---|---|
| Requisito | RF06 |
| Atores | Todos consultam; administrador cadastra categoria; administrador e triagem movem. |
| Pré-condição | Conta autenticada; peça disponível para mudança de localização. |
| Fluxo | Consultar por situação; navegar páginas; localizar a peça; alterar localização quando autorizado; cadastrar categorias para novas aprovações. |
| Alternativas | Atendente não altera localização. Peça vendida não pode ser movida. A categoria é definida na aprovação. |
| Resultado | Consulta ou mudança autorizada registrada. |
| Rotas | GET /api/produtos; GET/POST /api/categorias; PATCH /api/produtos/{id}/localizacao. |

## UC07 Registrar venda

| Campo | Descrição |
|---|---|
| Requisito | RF07 |
| Atores | Administrador ou atendente; desconto somente administrativo. |
| Pré-condição | Peças disponíveis e cliente ativo ou dados de um novo cliente. |
| Fluxo | Montar carrinho; identificar comprador; definir meio de recebimento; enviar com chave de idempotência; validar conta, peças e valores; gravar a transação; mostrar comprovante. |
| Alternativas | Peça indisponível, contato duplicado, cliente arquivado ou desconto não autorizado impedem a operação. Resposta perdida permite reenvio idêntico. |
| Resultado | Uma venda, seus itens, um recebimento e baixa das peças. |
| Rotas | POST /api/vendas; cabeçalhos Authorization e Idempotency-Key. |

## UC08 Consultar caixa e relatórios

| Campo | Descrição |
|---|---|
| Requisito | RF08 |
| Atores | Administrador. |
| Pré-condição | Conta administrativa e período válido. |
| Fluxo | Informar datas; listar movimento; consultar totais e agrupamentos por meio de recebimento e categoria; abrir os detalhes de uma venda. |
| Alternativas | Período invertido ou maior que dez anos é rejeitado. Intervalo vazio retorna zero e listas vazias. |
| Resultado | Receitas consultadas sem alteração do caixa. |
| Rotas | GET /api/vendas sem clienteId; GET /api/relatorios. |

## UC09 Autenticar e encerrar sessão

| Campo | Descrição |
|---|---|
| Requisito | RF09 |
| Atores | Pessoa com conta ativa. |
| Pré-condição | Conta cadastrada e credenciais conhecidas. |
| Fluxo | Informar usuário e senha; aplicar limitação de tentativas; validar credenciais; emitir token; usar operações privadas; sair e invalidar sessão. |
| Alternativas | Senha incorreta, conta inativa ou sessão expirada impedem acesso. Atualizar a página requer novo login porque o token fica em memória. |
| Resultado | Sessão emitida ou invalidada. |
| Rotas | POST /api/auth/login; GET /api/auth/me; POST /api/auth/logout. |

## UC10 Consultar auditoria

| Campo | Descrição |
|---|---|
| Requisito | RF10 |
| Atores | Administrador. |
| Pré-condição | Conta administrativa autenticada. |
| Fluxo | Consultar GET /api/auditoria por ferramenta de API; verificar perfil e solicitar a página de eventos. Não há tela ativa de auditoria no layout atual. |
| Alternativas | Perfil não administrativo recebe 403. Página sem eventos retorna lista vazia. |
| Resultado | Eventos consultados sem edição do histórico. |
| Rotas | GET /api/auditoria. |
