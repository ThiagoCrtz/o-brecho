# Executar e apresentar O Brechó

Siga os comandos do [README](README.md#executar-localmente): PostgreSQL do projeto em 55432, API em 8080 e frontend na URL do Vite, normalmente 5173. São dois terminais. Spring Boot precisa receber as variáveis do .env explicitamente; o arquivo do Compose não é carregado automaticamente.

`iniciar.ps1` conserva o fluxo anterior de copiar o build para o JAR. A configuração atual de segurança não libera explicitamente os arquivos estáticos; ele não é o caminho recomendado para a versão reconectada. Não remova volumes nem altere migrações aplicadas para resolver inicialização.

## Roteiro

1. Autenticar com conta real da API; não usar o login demonstrativo antigo.
2. Usar categoria existente, ou criar uma pela API como administrador (`POST /api/categorias`, corpo com `nome` e `descricao`). Não há formulário ativo de categoria.
3. Registrar doação e peça; conferir a situação pendente.
4. Aprovar como administrador com categoria, preço e localização.
5. Selecionar peça disponível e cliente, ou preencher novo cliente na venda.
6. Confirmar meio de recebimento e valor; conferir comprovante interno.
7. Consultar histórico e estoque. Para verificar caixa por datas, considerar a diferença documentada entre filtro da tela e intervalo normalizado da API.
8. Autenticar em outro navegador e conferir os mesmos registros.
9. Demonstrar permissões: somente administrador decide triagem, concede descontos e consulta caixa geral; todos consultam histórico com clienteId.

## Conferir as tabelas pelo PowerShell

```powershell
docker exec o-brecho-banco-1 psql -U brecho -d brecho -c "SELECT p.name, p.status, d.origin FROM product p JOIN donation d ON d.id=p.donation_id;"
docker exec o-brecho-banco-1 psql -U brecho -d brecho -c "SELECT * FROM sale ORDER BY created_at DESC;"
```

O nome do contêiner corresponde ao Compose de apresentação; confira `docker ps` se o ambiente for diferente. Triagem é estado da peça, não uma tabela separada.

## Reenvio, backup e limites

Se a resposta da venda se perder, confirme novamente a mesma venda mantendo a página aberta. O provedor conserva corpo e chave. Consulte o histórico antes de iniciar outra venda após uma resposta incerta.

O script `backup.ps1 -TestarRestauracao` realiza cópia e restauração em base separada. Há evidência histórica, sem repetição nesta atualização. Guarde backups fora do repositório e defina frequência, retenção e responsáveis.

Não exiba senhas, tokens ou .env. O comprovante não é nota fiscal; o sistema não processa cobrança bancária. A [monografia](docs/MonografiaBrecho.pdf) distingue implementação, evidências anteriores e avaliação institucional pendente.
