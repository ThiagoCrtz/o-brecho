# O Brechó integrado

## Iniciar

Abra o Docker Desktop. Na pasta do projeto, execute no PowerShell:

    powershell -ExecutionPolicy Bypass -File iniciar.ps1

Requisitos: Java 17+, Maven, Node.js/npm e Docker Desktop.
O comando instala dependências, compila as telas, testa o backend e inicia o sistema.
Abra http://localhost:8080. Frontend e API são servidos pelo mesmo processo.

O primeiro início cria o arquivo local .env com usuário administrativo e senha aleatória.
Consulte BOOTSTRAP_USERNAME e BOOTSTRAP_PASSWORD nesse arquivo. Não publique o arquivo.
Alterar a senha no arquivo não altera uma conta já existente.

O PostgreSQL exclusivo utiliza a porta local 55432 e o volume o-brecho_brecho-apresentacao.
Encerrar o Java não apaga os dados. Não remova o volume do Docker.

## Roteiro

1. Entrar com a conta administrativa.
2. Cadastrar uma categoria.
3. Em Doações e triagem, registrar uma doação e sua peça.
4. Avaliar a peça, informar categoria, preço e localização e aprovar.
5. Em Fazer venda, adicionar a peça e selecionar cliente cadastrado ou cadastrar um novo.
6. Informar Pix, Dinheiro ou Cartão e confirmar o registro do recebimento.
7. Conferir comprovante interno, caixa e histórico do cliente.
8. Na Equipe, criar contas de atendente e triagem para demonstrar as restrições.

Somente administrador decide triagem, concede desconto, consulta caixa/relatórios e gerencia contas.
Atendente vende pelo preço integral. Triagem consulta e movimenta peças disponíveis.
Os três perfis cadastram clientes e doações e consultam histórico individual.
Contatos exclusivos incluem cadastros arquivados.

O token fica somente em memória; atualizar a página exige novo login.
Em falha de comunicação durante uma venda, use Reenviar a mesma venda na mesma tela.
Não feche essa tela antes de confirmar o resultado.

## Backup

    powershell -ExecutionPolicy Bypass -File backup.ps1 -TestarRestauracao

O backup fica em backups. O teste restaura em outro banco e compara quantidades e totais,
sem substituir o banco original. Guarde uma cópia fora do computador com acesso restrito.
A frequência, retenção e responsabilidade institucional precisam ser acordadas com a ANG.

## Limites

O sistema registra recebimentos; não processa transações bancárias, emite documentos fiscais,
controla despesas ou oferece estornos. O ambiente local destina-se à apresentação.
Hospedagem pública, HTTPS e aceite da ANG não foram realizados.
O aceite institucional permanece pendente por indisponibilidade de validação com o cliente.
