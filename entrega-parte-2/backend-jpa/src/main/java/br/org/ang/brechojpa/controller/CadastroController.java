package br.org.ang.brechojpa.controller;

import br.org.ang.brechojpa.dto.Dtos.*;
import br.org.ang.brechojpa.service.CadastroService;
import br.org.ang.brechojpa.service.EstoqueService;
import br.org.ang.brechojpa.service.VendaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class CadastroController {
    private final CadastroService service;
    private final EstoqueService estoque;
    private final VendaService vendas;

    public CadastroController(CadastroService service, EstoqueService estoque, VendaService vendas) {
        this.service = service;
        this.estoque = estoque;
        this.vendas = vendas;
    }

    // ---------- Categorias ----------
    @GetMapping("/categorias")
    public List<CategoriaOut> categorias() {
        return service.categorias();
    }

    @GetMapping("/categorias/{id}")
    public CategoriaOut categoria(@PathVariable UUID id) {
        return service.categoriaPorId(id);
    }

    @PostMapping("/categorias")
    public ResponseEntity<CategoriaOut> criarCategoria(@Valid @RequestBody CategoriaIn in) {
        CategoriaOut out = service.criarCategoria(in);
        return ResponseEntity.created(URI.create("/api/categorias/" + out.id())).body(out);
    }

    @PutMapping("/categorias/{id}")
    public CategoriaOut editarCategoria(@PathVariable UUID id, @Valid @RequestBody CategoriaIn in) {
        return service.editarCategoria(id, in);
    }

    @DeleteMapping("/categorias/{id}")
    public ResponseEntity<Void> excluirCategoria(@PathVariable UUID id) {
        service.excluirCategoria(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categorias/{id}/produtos")
    public List<ProdutoOut> produtosDaCategoria(@PathVariable UUID id) {
        return estoque.porCategoria(id);
    }

    // ---------- Clientes ----------
    @GetMapping("/clientes")
    public List<ClienteOut> clientes() {
        return service.clientes();
    }

    @GetMapping("/clientes/{id}")
    public ClienteOut cliente(@PathVariable UUID id) {
        return service.clientePorId(id);
    }

    @PostMapping("/clientes")
    public ResponseEntity<ClienteOut> criarCliente(@Valid @RequestBody ClienteIn in) {
        ClienteOut out = service.criarCliente(in);
        return ResponseEntity.created(URI.create("/api/clientes/" + out.id())).body(out);
    }

    @PutMapping("/clientes/{id}")
    public ClienteOut editarCliente(@PathVariable UUID id, @Valid @RequestBody ClienteIn in) {
        return service.editarCliente(id, in);
    }

    @DeleteMapping("/clientes/{id}")
    public ResponseEntity<Void> arquivar(@PathVariable UUID id) {
        service.arquivarCliente(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/clientes/{id}/vendas")
    public List<VendaOut> historico(@PathVariable UUID id) {
        return vendas.listar(id);
    }

    // ---------- Equipe / funcionários ----------
    @GetMapping("/equipe")
    public List<FuncionarioOut> equipe() {
        return service.funcionarios();
    }

    @GetMapping("/equipe/{id}")
    public FuncionarioOut funcionario(@PathVariable UUID id) {
        return service.funcionarioPorId(id);
    }

    @PostMapping("/equipe")
    public ResponseEntity<FuncionarioOut> criarFuncionario(@Valid @RequestBody FuncionarioIn in) {
        FuncionarioOut out = service.criarFuncionario(in);
        return ResponseEntity.created(URI.create("/api/equipe/" + out.id())).body(out);
    }

    @PutMapping("/equipe/{id}")
    public FuncionarioOut editarFuncionario(@PathVariable UUID id, @Valid @RequestBody FuncionarioIn in) {
        return service.editarFuncionario(id, in);
    }

    /** Exclusão lógica: o funcionário fica inativo e o histórico é preservado. */
    @DeleteMapping("/equipe/{id}")
    public ResponseEntity<Void> arquivarFuncionario(@PathVariable UUID id) {
        service.arquivarFuncionario(id);
        return ResponseEntity.noContent().build();
    }
}
