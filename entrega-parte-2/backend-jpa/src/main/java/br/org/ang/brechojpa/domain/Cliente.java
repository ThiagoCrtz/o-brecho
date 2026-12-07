package br.org.ang.brechojpa.domain;
import jakarta.persistence.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="clientes")
public class Cliente {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @Column(nullable=false, length=120)
    private String nome;
    @Column(nullable=false, unique=true, length=25)
    private String telefone;
    @Column(unique=true, length=254)
    private String email;
    @Column(nullable=false, length=1000)
    private String observacoes;
    @Column(nullable=false)
    private boolean ativo;
    protected Cliente() {}
    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getTelefone() { return telefone; }
    public String getEmail() { return email; }
    public String getObservacoes() { return observacoes; }
    public boolean getAtivo() { return ativo; }
    public Cliente(String nome,String telefone,String email,String observacoes){editar(nome,telefone,email,observacoes);ativo=true;} public void editar(String nome,String telefone,String email,String observacoes){this.nome=nome;this.telefone=telefone;this.email=email;this.observacoes=observacoes;} public void arquivar(){ativo=false;}
}
