package br.org.ang.brechojpa.domain;
import jakarta.persistence.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="pagamentos")
public class Pagamento {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="venda_id",nullable=false,unique=true)
    private Venda venda;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=12)
    private MetodoPagamento metodo;
    @Column(nullable=false,precision=12,scale=2)
    private BigDecimal valor;
    @Column(nullable=false)
    private Instant pagoEm;
    protected Pagamento() {}
    public UUID getId() { return id; }
    public Venda getVenda() { return venda; }
    public MetodoPagamento getMetodo() { return metodo; }
    public BigDecimal getValor() { return valor; }
    public Instant getPagoEm() { return pagoEm; }
    public Pagamento(Venda venda,MetodoPagamento metodo,BigDecimal valor){this.venda=venda;this.metodo=metodo;this.valor=valor;this.pagoEm=Instant.now();}
}
