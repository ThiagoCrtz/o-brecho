package br.org.ang.brechojpa.domain;
import jakarta.persistence.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="itens_venda")
public class ItemVenda {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="venda_id",nullable=false)
    private Venda venda;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="produto_id",nullable=false,unique=true)
    private Produto produto;
    @Column(nullable=false,precision=12,scale=2)
    private BigDecimal precoOriginal;
    @Column(nullable=false,precision=12,scale=2)
    private BigDecimal precoUnitario;
    protected ItemVenda() {}
    public UUID getId() { return id; }
    public Venda getVenda() { return venda; }
    public Produto getProduto() { return produto; }
    public BigDecimal getPrecoOriginal() { return precoOriginal; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public ItemVenda(Venda venda,Produto produto){this.venda=venda;this.produto=produto;this.precoOriginal=produto.getPreco();this.precoUnitario=produto.getPreco();}
}
