package br.org.ang.brechojpa.controller;
import br.org.ang.brechojpa.domain.StatusProduto;
import br.org.ang.brechojpa.dto.Dtos.*;
import br.org.ang.brechojpa.service.EstoqueService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.net.URI;
import java.util.*;
@RestController @RequestMapping("/api")
public class EstoqueController {
    private final EstoqueService service;
    public EstoqueController(EstoqueService service) {this.service=service;}
    @GetMapping("/doacoes") public List<DoacaoOut> doacoes() {return service.doacoes();}
    @GetMapping("/doacoes/{id}") public DoacaoOut doacao(@PathVariable UUID id) {return service.doacaoPorId(id);}
    @PostMapping("/doacoes") public ResponseEntity<DoacaoOut> receber(@Valid @RequestBody DoacaoIn in) {var out=service.receber(in);return ResponseEntity.created(URI.create("/api/doacoes/"+out.id())).body(out);}
    @PutMapping("/doacoes/{id}") public DoacaoOut editarDoacao(@PathVariable UUID id,@Valid @RequestBody DoacaoUpdate in) {return service.editarDoacao(id,in);}
    @DeleteMapping("/doacoes/{id}") public ResponseEntity<Void> excluirDoacao(@PathVariable UUID id) {service.excluirDoacao(id);return ResponseEntity.noContent().build();}
    @GetMapping("/doacoes/{id}/produtos") public List<ProdutoOut> produtosDaDoacao(@PathVariable UUID id) {return service.porDoacao(id);}
    @GetMapping("/produtos") public List<ProdutoOut> produtos(@RequestParam(required=false) StatusProduto status) {return service.produtos(status);}
    @GetMapping("/produtos/{id}") public ProdutoOut produto(@PathVariable UUID id) {return service.produto(id);}
    @PostMapping("/produtos") public ResponseEntity<ProdutoOut> criarProduto(@Valid @RequestBody ProdutoIn in) {var out=service.criarProduto(in);return ResponseEntity.created(URI.create("/api/produtos/"+out.id())).body(out);}
    @PutMapping("/produtos/{id}") public ProdutoOut editarProduto(@PathVariable UUID id,@Valid @RequestBody ProdutoDados in) {return service.editarProduto(id,in);}
    @DeleteMapping("/produtos/{id}") public ResponseEntity<Void> excluirProduto(@PathVariable UUID id) {service.excluirProduto(id);return ResponseEntity.noContent().build();}
    @PostMapping("/triagens/{id}/aprovar") public ProdutoOut aprovar(@PathVariable UUID id,@Valid @RequestBody AprovarIn in) {return service.aprovar(id,in);}
    @PostMapping("/triagens/{id}/descartar") public ProdutoOut descartar(@PathVariable UUID id,@Valid @RequestBody MotivoIn in) {return service.descartar(id,in);}
    @PostMapping("/triagens/{id}/reavaliar") public ProdutoOut reavaliar(@PathVariable UUID id,@Valid @RequestBody MotivoIn in) {return service.reavaliar(id,in);}
    @PatchMapping("/produtos/{id}/localizacao") public ProdutoOut mover(@PathVariable UUID id,@Valid @RequestBody LocalizacaoIn in) {return service.mover(id,in);}
}
