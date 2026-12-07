package br.org.ang.brechojpa.service;
import br.org.ang.brechojpa.domain.*;
import br.org.ang.brechojpa.dto.Dtos.*;
import br.org.ang.brechojpa.repository.*;
import br.org.ang.brechojpa.mapper.BrechoMapper;
import br.org.ang.brechojpa.error.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @Transactional(readOnly=true)
public class EstoqueService {
    private final DoacaoRepository doacoes;private final ProdutoRepository produtos;private final CategoriaRepository categorias;private final FuncionarioRepository funcionarios;private final BrechoMapper mapper;
    public EstoqueService(DoacaoRepository doacoes,ProdutoRepository produtos,CategoriaRepository categorias,FuncionarioRepository funcionarios,BrechoMapper mapper) {this.doacoes=doacoes;this.produtos=produtos;this.categorias=categorias;this.funcionarios=funcionarios;this.mapper=mapper;}
    private Doacao doacao(UUID id) {return doacoes.findById(id).orElseThrow(()->ApiException.notFound("Doação não encontrada."));}
    private Doacao bloquearDoacao(UUID id) {return doacoes.lockById(id).orElseThrow(()->ApiException.notFound("Doação não encontrada."));}
    private Produto bloquearProduto(UUID id) {return produtos.lockById(id).orElseThrow(()->ApiException.notFound("Peça não encontrada."));}
    private void exigir(Produto p,StatusProduto status) {if(p.getStatus()!=status)throw ApiException.conflict("A peça deve estar no status "+status+".");}
    private DoacaoOut resposta(Doacao d) {return mapper.doacao(d,produtos.findByDoacaoId(d.getId()));}
    public List<DoacaoOut> doacoes() {return doacoes.findAll().stream().map(this::resposta).toList();}
    public DoacaoOut doacaoPorId(UUID id) {return resposta(doacao(id));}
    @Transactional public DoacaoOut receber(DoacaoIn in) {Funcionario f=funcionarios.findById(in.recebidaPorId()).orElseThrow(()->ApiException.notFound("Funcionário não encontrado."));if(!f.getAtivo())throw ApiException.conflict("Funcionário inativo.");Doacao d=doacoes.save(new Doacao(in.origem(),in.observacoes(),f));var pecas=in.produtos().stream().map(p->mapper.produtoNovo(d,p)).toList();produtos.saveAllAndFlush(pecas);return mapper.doacao(d,pecas);}
    @Transactional public DoacaoOut editarDoacao(UUID id,DoacaoUpdate in) {Doacao d=bloquearDoacao(id);d.editar(in.origem(),in.observacoes());return resposta(d);}
    @Transactional public void excluirDoacao(UUID id) {Doacao d=bloquearDoacao(id);if(produtos.existsByDoacaoId(id))throw ApiException.conflict("Retire as peças pendentes antes de excluir a doação.");doacoes.delete(d);doacoes.flush();}
    public List<ProdutoOut> produtos(StatusProduto status) {return (status==null?produtos.findAll():produtos.findByStatus(status)).stream().map(mapper::produto).toList();}
    public ProdutoOut produto(UUID id) {return mapper.produto(produtos.findById(id).orElseThrow(()->ApiException.notFound("Peça não encontrada.")));}
    public List<ProdutoOut> porDoacao(UUID id) {doacao(id);return produtos.findByDoacaoId(id).stream().map(mapper::produto).toList();}
    public List<ProdutoOut> porCategoria(UUID id) {if(!categorias.existsById(id))throw ApiException.notFound("Categoria não encontrada.");return produtos.findByCategoriaId(id).stream().map(mapper::produto).toList();}
    @Transactional public ProdutoOut criarProduto(ProdutoIn in) {return mapper.produto(produtos.saveAndFlush(mapper.produtoNovo(bloquearDoacao(in.doacaoId()),in.dados())));}
    @Transactional public ProdutoOut editarProduto(UUID id,ProdutoDados in) {Produto p=bloquearProduto(id);if(p.getStatus()==StatusProduto.VENDIDO)throw ApiException.conflict("Peça vendida não pode ser alterada.");mapper.editarProduto(p,in);return mapper.produto(p);}
    @Transactional public void excluirProduto(UUID id) {Produto p=bloquearProduto(id);exigir(p,StatusProduto.PENDENTE);produtos.delete(p);produtos.flush();}
    @Transactional public ProdutoOut aprovar(UUID id,AprovarIn in) {Produto p=bloquearProduto(id);exigir(p,StatusProduto.PENDENTE);Categoria c=categorias.findById(in.categoriaId()).orElseThrow(()->ApiException.notFound("Categoria não encontrada."));p.aprovar(c,in.preco(),in.localizacao());return mapper.produto(p);}
    @Transactional public ProdutoOut descartar(UUID id,MotivoIn in) {Produto p=bloquearProduto(id);exigir(p,StatusProduto.PENDENTE);p.descartar(in.motivo());return mapper.produto(p);}
    @Transactional public ProdutoOut reavaliar(UUID id,MotivoIn in) {Produto p=bloquearProduto(id);exigir(p,StatusProduto.DESCARTADO);p.reavaliar(in.motivo());return mapper.produto(p);}
    @Transactional public ProdutoOut mover(UUID id,LocalizacaoIn in) {Produto p=bloquearProduto(id);exigir(p,StatusProduto.DISPONIVEL);p.mover(in.localizacao());return mapper.produto(p);}
}
