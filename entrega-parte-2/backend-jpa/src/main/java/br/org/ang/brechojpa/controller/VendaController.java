package br.org.ang.brechojpa.controller;
import br.org.ang.brechojpa.dto.Dtos.*;
import br.org.ang.brechojpa.service.VendaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.net.URI;
import java.util.*;
@RestController
public class VendaController {
    private final VendaService service;
    public VendaController(VendaService service) {this.service=service;}
    @GetMapping("/health") public Map<String,String> health() {return Map.of("status","UP");}
    @GetMapping("/api/vendas") public List<VendaOut> vendas(@RequestParam(required=false) UUID clienteId) {return service.listar(clienteId);}
    @GetMapping("/api/vendas/{id}") public VendaOut venda(@PathVariable UUID id) {return service.buscar(id);}
    @PostMapping("/api/vendas") public ResponseEntity<VendaOut> vender(@Valid @RequestBody VendaIn in) {var out=service.vender(in);return ResponseEntity.created(URI.create("/api/vendas/"+out.id())).body(out);}
}
