package br.org.ang.brechojpa.service;

import br.org.ang.brechojpa.domain.*;
import br.org.ang.brechojpa.dto.Dtos.*;
import br.org.ang.brechojpa.error.ApiException;
import br.org.ang.brechojpa.mapper.BrechoMapper;
import br.org.ang.brechojpa.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Cadastros de apoio: categorias, clientes e funcionários.
 * As regras de negócio ficam aqui, nunca nos controllers.
 */
@Service
@Transactional(readOnly = true)
public class CadastroService {
    private final CategoriaRepository categorias;
    private final ClienteRepository clientes;
    private final ProdutoRepository produtos;
    private final FuncionarioRepository funcionarios;
    private final BrechoMapper mapper;

    public CadastroService(CategoriaRepository categorias, ClienteRepository clientes,
                           ProdutoRepository produtos, FuncionarioRepository funcionarios,
                           BrechoMapper mapper) {
        this.categorias = categorias;
        this.clientes = clientes;
        this.produtos = produtos;
        this.funcionarios = funcionarios;
        this.mapper = mapper;
    }

    private Categoria categoria(UUID id) {
        return categorias.findById(id).orElseThrow(() -> ApiException.notFound("Categoria não encontrada."));
    }

    private Cliente cliente(UUID id) {
        return clientes.findById(id).orElseThrow(() -> ApiException.notFound("Cliente não encontrado."));
    }

    private Funcionario funcionario(UUID id) {
        return funcionarios.findById(id).orElseThrow(() -> ApiException.notFound("Funcionário não encontrado."));
    }

    // ---------- Categorias ----------
    public List<CategoriaOut> categorias() {
        return categorias.findAll().stream().map(mapper::categoria).toList();
    }

    public CategoriaOut categoriaPorId(UUID id) {
        return mapper.categoria(categoria(id));
    }

    @Transactional
    public CategoriaOut criarCategoria(CategoriaIn in) {
        String nome = in.nome().strip();
        if (categorias.existsByNomeIgnoreCase(nome)) {
            throw ApiException.conflict("Já existe uma categoria com esse nome.");
        }
        return mapper.categoria(categorias.saveAndFlush(new Categoria(nome, in.descricao())));
    }

    @Transactional
    public CategoriaOut editarCategoria(UUID id, CategoriaIn in) {
        Categoria c = categoria(id);
        String nome = in.nome().strip();
        if (!c.getNome().equalsIgnoreCase(nome) && categorias.existsByNomeIgnoreCase(nome)) {
            throw ApiException.conflict("Já existe uma categoria com esse nome.");
        }
        c.editar(nome, in.descricao());
        categorias.flush();
        return mapper.categoria(c);
    }

    @Transactional
    public void excluirCategoria(UUID id) {
        Categoria c = categoria(id);
        if (produtos.existsByCategoriaId(id)) {
            throw ApiException.conflict("Categoria vinculada a peças. Altere a categoria das peças antes de excluir.");
        }
        categorias.delete(c);
        categorias.flush();
    }

    // ---------- Clientes ----------
    public List<ClienteOut> clientes() {
        return clientes.findAll().stream().map(mapper::cliente).toList();
    }

    public ClienteOut clientePorId(UUID id) {
        return mapper.cliente(cliente(id));
    }

    private String telefone(String s) {
        String normalizado = s.replaceAll("[^0-9]", "");
        if (normalizado.length() < 8 || normalizado.length() > 15) {
            throw ApiException.invalid("O telefone deve ter de 8 a 15 dígitos.");
        }
        return normalizado;
    }

    private String email(String s) {
        return s == null || s.isBlank() ? null : s.strip().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public ClienteOut criarCliente(ClienteIn in) {
        String telefone = telefone(in.telefone());
        String email = email(in.email());
        if (clientes.existsByTelefone(telefone) || (email != null && clientes.existsByEmail(email))) {
            throw ApiException.conflict("Telefone ou e-mail já cadastrado para outro cliente.");
        }
        return mapper.cliente(clientes.saveAndFlush(
                new Cliente(in.nome().strip(), telefone, email, in.observacoes())));
    }

    @Transactional
    public ClienteOut editarCliente(UUID id, ClienteIn in) {
        Cliente c = clientes.lockById(id).orElseThrow(() -> ApiException.notFound("Cliente não encontrado."));
        if (!c.getAtivo()) {
            throw ApiException.conflict("Cliente arquivado não pode ser editado.");
        }
        String telefone = telefone(in.telefone());
        String email = email(in.email());
        if (clientes.existsByTelefoneAndIdNot(telefone, id)
                || (email != null && clientes.existsByEmailAndIdNot(email, id))) {
            throw ApiException.conflict("Telefone ou e-mail já cadastrado para outro cliente.");
        }
        c.editar(in.nome().strip(), telefone, email, in.observacoes());
        clientes.flush();
        return mapper.cliente(c);
    }

    @Transactional
    public void arquivarCliente(UUID id) {
        Cliente c = clientes.lockById(id).orElseThrow(() -> ApiException.notFound("Cliente não encontrado."));
        c.arquivar();
        clientes.flush();
    }

    // ---------- Funcionários / equipe ----------
    public List<FuncionarioOut> funcionarios() {
        return funcionarios.findAll().stream().map(mapper::funcionario).toList();
    }

    public FuncionarioOut funcionarioPorId(UUID id) {
        return mapper.funcionario(funcionario(id));
    }

    @Transactional
    public FuncionarioOut criarFuncionario(FuncionarioIn in) {
        boolean ativo = in.ativo() == null || in.ativo();
        Funcionario f = new Funcionario(in.nome().strip(), in.perfil(), ativo);
        return mapper.funcionario(funcionarios.saveAndFlush(f));
    }

    @Transactional
    public FuncionarioOut editarFuncionario(UUID id, FuncionarioIn in) {
        Funcionario f = funcionarios.lockById(id)
                .orElseThrow(() -> ApiException.notFound("Funcionário não encontrado."));
        boolean novoAtivo = in.ativo() == null ? f.getAtivo() : in.ativo();
        boolean perdeAdministradorAtivo = f.getAtivo()
                && f.getPerfil() == Perfil.ADMINISTRADOR
                && (!novoAtivo || in.perfil() != Perfil.ADMINISTRADOR);
        if (perdeAdministradorAtivo && funcionarios.countByPerfilAndAtivoTrue(Perfil.ADMINISTRADOR) <= 1) {
            throw ApiException.conflict("É necessário manter ao menos um administrador ativo.");
        }
        f.editar(in.nome().strip(), in.perfil());
        f.definirAtivo(novoAtivo);
        funcionarios.flush();
        return mapper.funcionario(f);
    }

    /**
     * Exclusão lógica: preserva doações e vendas já registradas por esse funcionário.
     * Para remover o acesso, o cadastro fica inativo e não pode receber novas operações.
     */
    @Transactional
    public void arquivarFuncionario(UUID id) {
        Funcionario f = funcionarios.lockById(id)
                .orElseThrow(() -> ApiException.notFound("Funcionário não encontrado."));
        if (!f.getAtivo()) {
            return;
        }
        if (f.getPerfil() == Perfil.ADMINISTRADOR
                && funcionarios.countByPerfilAndAtivoTrue(Perfil.ADMINISTRADOR) <= 1) {
            throw ApiException.conflict("É necessário manter ao menos um administrador ativo.");
        }
        f.definirAtivo(false);
        funcionarios.flush();
    }
}
