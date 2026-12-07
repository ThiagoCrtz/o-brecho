package br.org.ang.brechojpa.domain;
import jakarta.persistence.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="vendas")
public class Venda {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="cliente_id",nullable=false)
    private Cliente cliente;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="funcionario_id",nullable=false)
    private Funcionario funcionario;
    @Column(nullable=false,updatable=false)
    private Instant criadaEm;
    @Column(nullable=false,precision=12,scale=2)
    private BigDecimal total;
    @OneToMany(mappedBy="venda",cascade=CascadeType.ALL)
    private List<ItemVenda> itens = new ArrayList<>();
    @OneToOne(mappedBy="venda",cascade=CascadeType.ALL,optional=false,fetch=FetchType.LAZY)
    private Pagamento pagamento;
    protected Venda() {}
    public UUID getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Funcionario getFuncionario() { return funcionario; }
    public Instant getCriadaEm() { return criadaEm; }
    public BigDecimal getTotal() { return total; }
    public List<ItemVenda> getItens() { return Collections.unmodifiableList(itens); }
    public Pagamento getPagamento() { return pagamento; }
    public Venda(Cliente cliente,Funcionario funcionario,List<Produto> produtos,MetodoPagamento metodo){this.cliente=cliente;this.funcionario=funcionario;this.criadaEm=Instant.now();this.total=BigDecimal.ZERO;for(Produto p:produtos){itens.add(new ItemVenda(this,p));total=total.add(p.getPreco());}this.pagamento=new Pagamento(this,metodo,total);}
}
