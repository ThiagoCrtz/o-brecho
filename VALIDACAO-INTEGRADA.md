> **Registro histórico:** este material descreve uma etapa anterior e não define o comportamento atual. Consulte o [estado atual](docs/estado-atual.md) e o contrato da API. Regras, telas e resultados antigos não são evidência da versão reconectada.

# Validação de 30 de novembro de 2026

O frontend integrado utiliza a API Java e o PostgreSQL. A tela de entrada não oferece
contas locais de demonstração. Os identificadores trafegam como UUIDs.

## Evidências

- Checagem de tipos e build do frontend concluídos.
- Suíte do backend: 31 testes aprovados, incluindo autorização, contatos exclusivos,
  transações, valores monetários, reenvio e concorrência sobre a mesma peça.
- Fluxo executado no Chrome pelo navegador: login administrativo, cadastro de categoria,
  recebimento de doação, aprovação, disponibilidade, venda de R$ 30,00 por R$ 29,99,
  recebimento, comprovante, caixa e histórico individual.
- Contas de atendente e triagem: menus administrativos ausentes e consultas diretas
  de caixa/relatório recusadas pela API com HTTP 403.
- Layout móvel verificado em 390 × 844 pixels sem transbordamento horizontal.
- Atualizar a página remove a sessão em memória e exige novo login.
- Reenvio pela interface após perda simulada da resposta de uma venda concluída
  recuperou a operação. O banco foi consultado para conferir vendas, itens, recebimentos e baixas.
- Backup PostgreSQL restaurado em banco separado; quantidades de clientes e peças e
  quantidades/totais de vendas e recebimentos coincidiram com o original.

As capturas e os resultados detalhados locais estão na pasta .work; backups e resultados
da restauração estão em backups. Esses diretórios não são publicados por conter registros locais.
Foram utilizados dados fictícios e as contas temporárias de teste foram desativadas.

## Alcance

Os testes demonstram funcionamento técnico local. Não constituem aceite da ANG,
avaliação com operadores, certificação de acessibilidade, teste de carga em produção
ou implantação pública. A validação com o cliente não pôde ser realizada antes da
apresentação e permanece pendente.

Os arquivos antigos de demonstração ainda existentes no código não são a entrada da
aplicação atual. Os oito testes legados do protótipo não são prova da integração.
