package br.org.ang.brechojpa.mapper;
import br.org.ang.brechojpa.domain.*;
import br.org.ang.brechojpa.dto.Dtos.*;
import org.springframework.stereotype.Component;
@Component
public class BrechoMapper {
    public CategoriaOut categoria(Categoria c) {return new CategoriaOut(c.getId(),c.getNome(),c.getDescricao());}
    public ClienteOut cliente(Cliente c) {return new ClienteOut(c.getId(),c.getNome(),c.getTelefone(),c.getEmail(),c.getObservacoes(),c.getAtivo());}
    public FuncionarioOut funcionario(Funcionario f) {return new FuncionarioOut(f.getId(),f.getNome(),f.getPerfil(),f.getAtivo());}
    public Produto produtoNovo(Doacao d,ProdutoDados p) {return new Produto(d,p.nome(),p.descricao(),p.tamanho(),p.marca(),p.condicao(),p.observacoes());}
    public void editarProduto(Produto p,ProdutoDados d) {p.editar(d.nome(),d.descricao(),d.tamanho(),d.marca(),d.condicao(),d.observacoes());}
    public ProdutoOut produto(Produto p) {Categoria c=p.getCategoria();return new ProdutoOut(p.getId(),p.getDoacao().getId(),p.getNome(),p.getDescricao(),p.getTamanho(),p.getMarca(),p.getCondicao(),c==null?null:c.getId(),c==null?null:c.getNome(),p.getPreco(),p.getStatus(),p.getLocalizacao(),p.getObservacoes());}
    public DoacaoOut doacao(Doacao d,java.util.List<Produto> produtos) {return new DoacaoOut(d.getId(),d.getOrigem(),d.getObservacoes(),d.getRecebidaEm(),d.getRecebidaPor().getId(),produtos.stream().map(this::produto).toList());}
    public ItemOut item(ItemVenda i) {return new ItemOut(i.getId(),i.getProduto().getId(),i.getProduto().getNome(),i.getPrecoOriginal(),i.getPrecoUnitario());}
    public PagamentoOut pagamento(Pagamento p) {return new PagamentoOut(p.getId(),p.getMetodo(),p.getValor(),p.getPagoEm());}
    public VendaOut venda(Venda v) {return new VendaOut(v.getId(),v.getCliente().getId(),v.getCliente().getNome(),v.getFuncionario().getId(),v.getCriadaEm(),v.getTotal(),v.getItens().stream().map(this::item).toList(),pagamento(v.getPagamento()));}
}
