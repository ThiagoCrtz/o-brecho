package br.org.ang.brechojpa.service;
import br.org.ang.brechojpa.domain.*;
import br.org.ang.brechojpa.dto.Dtos.*;
import br.org.ang.brechojpa.repository.*;
import br.org.ang.brechojpa.mapper.BrechoMapper;
import br.org.ang.brechojpa.error.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.math.BigDecimal;
@Service @Transactional(readOnly=true)
public class VendaService {
    private final VendaRepository vendas;private final ClienteRepository clientes;private final FuncionarioRepository funcionarios;private final ProdutoRepository produtos;private final BrechoMapper mapper;
    public VendaService(VendaRepository vendas,ClienteRepository clientes,FuncionarioRepository funcionarios,ProdutoRepository produtos,BrechoMapper mapper) {this.vendas=vendas;this.clientes=clientes;this.funcionarios=funcionarios;this.produtos=produtos;this.mapper=mapper;}
    public List<VendaOut> listar(UUID clienteId) {if(clienteId!=null&&!clientes.existsById(clienteId))throw ApiException.notFound("Cliente não encontrado.");return (clienteId==null?vendas.findAll():vendas.findByClienteId(clienteId)).stream().map(mapper::venda).toList();}
    public VendaOut buscar(UUID id) {return mapper.venda(vendas.findById(id).orElseThrow(()->ApiException.notFound("Venda não encontrada.")));}
    @Transactional public VendaOut vender(VendaIn in) {
        Cliente cliente=clientes.lockById(in.clienteId()).orElseThrow(()->ApiException.notFound("Cliente não encontrado."));
        if(!cliente.getAtivo())throw ApiException.conflict("Cliente arquivado.");
        Funcionario f=funcionarios.findById(in.funcionarioId()).orElseThrow(()->ApiException.notFound("Funcionário não encontrado."));
        if(!f.getAtivo()||f.getPerfil()==Perfil.TRIAGEM)throw ApiException.invalid("Funcionário não habilitado para venda.");
        if(new HashSet<>(in.produtoIds()).size()!=in.produtoIds().size())throw ApiException.invalid("Não repita peças na mesma venda.");
        List<Produto> pecas=new ArrayList<>();BigDecimal total=BigDecimal.ZERO;
        for(UUID id:in.produtoIds().stream().sorted().toList()) {
            Produto p=produtos.lockById(id).orElseThrow(()->ApiException.notFound("Peça não encontrada."));
            if(p.getStatus()!=StatusProduto.DISPONIVEL)throw ApiException.conflict("Peça indisponível: "+id);
            pecas.add(p);total=total.add(p.getPreco());
        }
        if(total.compareTo(new BigDecimal("9999999999.99"))>0)throw ApiException.invalid("Total acima do limite monetário.");
        Venda v=new Venda(cliente,f,pecas,in.metodo());pecas.forEach(Produto::vender);
        return mapper.venda(vendas.saveAndFlush(v));
    }
}
