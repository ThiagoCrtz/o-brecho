package br.org.ang.brechojpa.domain;
import jakarta.persistence.*;
import java.util.UUID;
@Entity
@Table(name="funcionarios")
public class Funcionario {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @Column(nullable=false,length=120)
    private String nome;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20)
    private Perfil perfil;
    @Column(nullable=false)
    private boolean ativo;
    protected Funcionario() {}
    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public Perfil getPerfil() { return perfil; }
    public boolean getAtivo() { return ativo; }
    public Funcionario(String nome,Perfil perfil){this(nome,perfil,true);}
    public Funcionario(String nome,Perfil perfil,boolean ativo){editar(nome,perfil);this.ativo=ativo;}
    public void editar(String nome,Perfil perfil){this.nome=nome;this.perfil=perfil;}
    public void definirAtivo(boolean ativo){this.ativo=ativo;}
}
