# Classes da implementação Java

Recorte do caso de uso de venda, sem inventar entidades JPA:

```mermaid
classDiagram
    class Actor {
      UUID id
      String nome
      Role role
      requireManager()
      requireApproval()
      requireSales()
    }
    class Product {
      UUID id
      String status
      BigDecimal price
      requireStatus(expected)
    }
    class Pricing {
      money(value)
      distribute(prices,total)
    }
    class SaleRepository {
      <<interface>>
      byRequestKey()
      create()
      item()
      detail()
      list()
      report()
    }
    SaleController --> SaleService
    SaleService ..> Actor
    SaleService ..> Product
    SaleService ..> Pricing
    SaleService --> SaleRepository
    SaleService --> InventoryRepository
    SaleService --> DirectoryRepository
    SaleService --> IdentityRepository
    SaleService --> AuditRepository
    SaleRepository <|.. JdbcSaleRepository
```

Actor, Product e StaffAccount são records; Role enumera ADMINISTRADOR, ATENDENTE e TRIAGEM. Commands reúne DTOs com Bean Validation. RuleViolation expressa erros de negócio. Não há classe persistente Triagem: product.status e audit_event representam a avaliação.

InventoryService coordena doações, triagem e localização; DirectoryService gerencia clientes/categorias; TeamService gerencia contas; AuthService e SessionIssuer tratam sessões. Os serviços dependem de portas implementadas em infrastructure com JdbcTemplate.

`requireManager` exige administrador nas decisões de triagem. Apesar do nome, `requireApproval` permite administrador/triagem e é usado na movimentação de localização. SaleService autoriza venda e verifica separadamente os dois tipos de desconto.

O [desenho original](imagens/diagrama-classes-original.jpeg) é histórico. Agendamento não existe no escopo atual. Relatório é consulta, não tabela. Consulte o [DER](../der/DER.md) para relações físicas e unicidade de sale_item.product_id.
