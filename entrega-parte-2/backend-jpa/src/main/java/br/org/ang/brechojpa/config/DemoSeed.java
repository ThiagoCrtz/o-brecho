package br.org.ang.brechojpa.config;

import br.org.ang.brechojpa.domain.*;
import br.org.ang.brechojpa.dto.Dtos.*;
import br.org.ang.brechojpa.repository.FuncionarioRepository;
import br.org.ang.brechojpa.service.CadastroService;
import br.org.ang.brechojpa.service.EstoqueService;
import br.org.ang.brechojpa.service.VendaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeding de demonstração. Roda apenas quando a tabela de funcionários está vazia
 * e usa os mesmos serviços da API, portanto respeita todas as regras de negócio.
 *
 * Dados criados: 3 funcionários (um de cada perfil), 2 categorias, 1 cliente,
 * 1 doação com 4 peças (PENDENTE, DISPONIVEL, VENDIDO e DESCARTADO),
 * 1 venda com item e pagamento.
 */
@Component
public class DemoSeed implements CommandLineRunner {
    private final FuncionarioRepository funcionarios;
    private final CadastroService cadastro;
    private final EstoqueService estoque;
    private final VendaService vendas;

    public DemoSeed(FuncionarioRepository funcionarios, CadastroService cadastro,
                    EstoqueService estoque, VendaService vendas) {
        this.funcionarios = funcionarios;
        this.cadastro = cadastro;
        this.estoque = estoque;
        this.vendas = vendas;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (funcionarios.count() > 0) {
            return;
        }

        Funcionario admin = funcionarios.save(new Funcionario("Administrador Demo", Perfil.ADMINISTRADOR));
        funcionarios.save(new Funcionario("Atendente Demo", Perfil.ATENDENTE));
        funcionarios.save(new Funcionario("Triagem Demo", Perfil.TRIAGEM));

        CategoriaOut roupas = cadastro.criarCategoria(new CategoriaIn("Roupas", "Vestuário doado"));
        cadastro.criarCategoria(new CategoriaIn("Calçados", "Sapatos e tênis"));

        ClienteOut cliente = cadastro.criarCliente(
                new ClienteIn("Cliente Demo", "15999990001", "cliente@example.test", "Cadastro fictício"));

        DoacaoOut doacao = estoque.receber(new DoacaoIn(
                "Comunidade - demonstração",
                "Dados fictícios",
                admin.getId(),
                List.of(
                        new ProdutoDados("Camisa", "Algodão", "M", "Sem marca", "BOM", ""),
                        new ProdutoDados("Calça", "Jeans", "40", "Sem marca", "BOM", ""),
                        new ProdutoDados("Casaco", "Inverno", "G", "Sem marca", "BOM", ""),
                        new ProdutoDados("Blusa com mancha", "Malha", "P", "Sem marca", "REGULAR", ""))));

        ProdutoOut camisa = doacao.produtos().get(0);
        ProdutoOut calca = doacao.produtos().get(1);
        ProdutoOut blusa = doacao.produtos().get(3);

        estoque.aprovar(camisa.id(), new AprovarIn(roupas.id(), new BigDecimal("25.00"), "Arara A"));
        estoque.aprovar(calca.id(), new AprovarIn(roupas.id(), new BigDecimal("40.00"), "Arara B"));
        estoque.descartar(blusa.id(), new MotivoIn("Mancha irreparável"));

        vendas.vender(new VendaIn(cliente.id(), admin.getId(), List.of(camisa.id()), MetodoPagamento.PIX));
    }
}
