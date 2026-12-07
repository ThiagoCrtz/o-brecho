package br.org.ang.brechojpa.domain;
import jakarta.persistence.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="produtos")
public class Produto {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="doacao_id",nullable=false)
    private Doacao doacao;
    @Column(nullable=false,length=120)
    private String nome;
    @Column(nullable=false,length=1000)
    private String descricao;
    @Column(nullable=false,length=30)
    private String tamanho;
    @Column(nullable=false,length=80)
    private String marca;
    @Column(nullable=false,length=30)
    private String condicao;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="categoria_id")
    private Categoria categoria;
    @Column(nullable=false,precision=12,scale=2)
    private BigDecimal preco;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20)
    private StatusProduto status;
    @Column(nullable=false,length=120)
    private String localizacao;
    @Column(nullable=false,length=1000)
    private String observacoes;
    protected Produto() {}
    public UUID getId() { return id; }
    public Doacao getDoacao() { return doacao; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getTamanho() { return tamanho; }
    public String getMarca() { return marca; }
    public String getCondicao() { return condicao; }
    public Categoria getCategoria() { return categoria; }
    public BigDecimal getPreco() { return preco; }
    public StatusProduto getStatus() { return status; }
    public String getLocalizacao() { return localizacao; }
    public String getObservacoes() { return observacoes; }
    public Produto(Doacao doacao,String nome,String descricao,String tamanho,String marca,String condicao,String observacoes){this.doacao=doacao;editar(nome,descricao,tamanho,marca,condicao,observacoes);this.preco=BigDecimal.ZERO;this.status=StatusProduto.PENDENTE;this.localizacao="Mesa de Triagem";}
public void editar(String nome,String descricao,String tamanho,String marca,String condicao,String observacoes){this.nome=nome;this.descricao=descricao;this.tamanho=tamanho;this.marca=marca;this.condicao=condicao;this.observacoes=observacoes;}
public void aprovar(Categoria categoria,BigDecimal preco,String localizacao){this.categoria=categoria;this.preco=preco;this.localizacao=localizacao;this.status=StatusProduto.DISPONIVEL;}
public void descartar(String motivo){this.status=StatusProduto.DESCARTADO;this.observacoes=motivo;}
public void reavaliar(String motivo){this.status=StatusProduto.PENDENTE;this.observacoes=motivo;this.categoria=null;this.preco=BigDecimal.ZERO;this.localizacao="Mesa de Triagem";}
public void mover(String localizacao){this.localizacao=localizacao;} public void vender(){this.status=StatusProduto.VENDIDO;}
}
