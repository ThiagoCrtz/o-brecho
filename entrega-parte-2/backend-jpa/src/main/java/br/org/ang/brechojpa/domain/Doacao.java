package br.org.ang.brechojpa.domain;
import jakarta.persistence.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="doacoes")
public class Doacao {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @Column(nullable=false,length=160)
    private String origem;
    @Column(nullable=false,length=1000)
    private String observacoes;
    @Column(nullable=false,updatable=false)
    private Instant recebidaEm;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="recebida_por_id",nullable=false)
    private Funcionario recebidaPor;
    @OneToMany(mappedBy="doacao")
    private List<Produto> produtos = new ArrayList<>();
    protected Doacao() {}
    public UUID getId() { return id; }
    public String getOrigem() { return origem; }
    public String getObservacoes() { return observacoes; }
    public Instant getRecebidaEm() { return recebidaEm; }
    public Funcionario getRecebidaPor() { return recebidaPor; }
    public List<Produto> getProdutos() { return Collections.unmodifiableList(produtos); }
    public Doacao(String origem,String observacoes,Funcionario recebidaPor){editar(origem,observacoes);this.recebidaPor=recebidaPor;this.recebidaEm=Instant.now();} public void editar(String origem,String observacoes){this.origem=origem;this.observacoes=observacoes;}
}
