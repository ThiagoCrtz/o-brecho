# Atores e casos de uso atuais

O quadro abaixo é uma visão de participação; o diagrama UML está na [monografia](../MonografiaBrecho.pdf). Os três atores são Administrador, Atendente e Triagem. Cliente comprador não tem conta de acesso.

```mermaid
flowchart LR
  ADM[Administrador] --> COMUM[Clientes, doações, consultas e histórico]
  AT[Atendente] --> COMUM
  TR[Triagem] --> COMUM
  ADM --> VENDA[Registrar venda]
  AT --> VENDA
  ADM --> MOV[Mover peça disponível]
  TR --> MOV
  ADM --> GESTAO[Decidir triagem, descontos, caixa, contas e auditoria]
```

Aprovar, descartar e reavaliar são administrativos. Todos autenticam e encerram sessão. Cadastro de categoria e arquivamento de cliente exigem administrador. Localização, cadastro de categoria e auditoria não possuem tela própria na entrada ativa.

Os diagramas em imagens/ são históricos. A regra não depende do nome Aline, Clara ou outra pessoa: depende do perfil persistido e validado pelo servidor. Veja os [casos detalhados](casos-de-uso-detalhados.md).
