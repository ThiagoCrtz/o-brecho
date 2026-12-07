package br.org.ang.brechojpa.domain;
import jakarta.persistence.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="categorias")
public class Categoria {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @Column(nullable=false, unique=true, length=120)
    private String nome;
    @Column(nullable=false, length=500)
    private String descricao;
    protected Categoria() {}
    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public Categoria(String nome,String descricao){editar(nome,descricao);} public void editar(String nome,String descricao){this.nome=nome;this.descricao=descricao;}
}
