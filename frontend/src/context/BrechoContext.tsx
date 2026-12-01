import React, { createContext, useContext, useState, useEffect, useRef } from 'react'
import {
  Cliente,
  Funcionario,
  Produto,
  Categoria,
  Doacao,
  Triagem,
  Venda,
  ItemVenda,
  Pagamento,
  PaginaApp
} from '../types'
import { isGestor } from '../utils/permissions'
import { api, configureSession, ApiError } from '../services/api'
import { emptyStore, loadStore, loadSales, localId, serverId, roleCode, staffRow, conditionCode } from '../services/serverStore'

export interface NovaPecaDoacaoInput {
  nome: string
  descricao: string
  tamanho: string
  marca: string
  estado: string
}

export interface NotificacaoSistema {
  id: number
  titulo: string
  detalhe?: string
  tipo: 'sucesso' | 'aviso' | 'erro'
}

export interface ResumoVendaConcluida {
  vendaId: number
  clienteNome: string
  atendenteNome: string
  data: string
  metodoPagamento: string
  valorTotal: number
  somaOriginal: number
  itens: {
    id: number
    nome: string
    precoOriginal: number
    precoVendido: number
  }[]
}

interface BrechoContextType {
  usuarioLogado: Funcionario | null
  login: (usuario: string, senha: string) => Promise<{ success: boolean; error?: string }>
  logout: () => void
  paginaAtual: PaginaApp
  go: (pagina: PaginaApp) => void

  // Feedback Visual (Toasts e Comprovante de Venda)
  notificacoes: NotificacaoSistema[]
  mostrarNotificacao: (titulo: string, tipo?: 'sucesso' | 'aviso' | 'erro', detalhe?: string) => void
  fecharNotificacao: (id: number) => void
  resumoUltimaVenda: ResumoVendaConcluida | null
  fecharResumoVenda: () => void

  // As 9 Tabelas Estritas do DER
  categorias: Categoria[]
  doacoes: Doacao[]
  produtos: Produto[]
  triagens: Triagem[]
  clientes: Cliente[]
  atendentes: Funcionario[]
  vendas: Venda[]
  itensVenda: ItemVenda[]
  pagamentos: Pagamento[]

  // Consultas Relacionais (JOINs)
  obterNomeCategoria: (categoria_id: number | null) => string

  // Operações de DOACAO + TRIAGEM + PRODUTO
  receberDoacao: (dados: {
    data_recebimento: string
    origem: string
    observacao: string
    funcionario_id: number
    pecas: NovaPecaDoacaoInput[]
  }) => Promise<boolean>
  aprovarTriagem: (dados: {
    triagem_id: number
    categoria_id: number
    preco: number
    tamanho: string
    marca: string
    estado: string
    localizacao: string
    observacao: string
  }) => Promise<boolean>
  reprovarTriagem: (triagem_id: number, observacao: string) => Promise<boolean>
  reavaliarTriagem: (triagem_id: number) => Promise<boolean>
  excluirTriagem: (triagem_id: number) => boolean

  // Operações de VENDA + ITEM_VENDA + PAGAMENTO
  carrinhoIds: number[]
  precosNegociados: Record<number, number>
  valorFinalNegociado: number | null
  setValorFinalNegociado: (valor: number | null) => void
  alterarPrecoItemCarrinho: (produtoId: number, novoPreco: number) => void
  modoClienteAtual: 'cadastrado' | 'avulso'
  setModoClienteAtual: (modo: 'cadastrado' | 'avulso') => void
  clienteSelecionadoId: number | null
  setClienteSelecionadoId: (id: number | null) => void
  clienteAvulsoNome: string
  setClienteAvulsoNome: (n: string) => void
  clienteAvulsoNumero: string
  setClienteAvulsoNumero: (num: string) => void
  formaPagamento: string
  setFormaPagamento: (f: string) => void
  filtroProdutoTexto: string
  setFiltroProdutoTexto: (t: string) => void
  filtroProdutoCategoriaId: number | null
  setFiltroProdutoCategoriaId: (id: number | null) => void
  cadastrarProduto: (dados: {
    categoria_id: number
    nome: string
    descricao: string
    tamanho: string
    marca: string
    estado: string
    preco: number
    localizacao: string
  }) => boolean
  abrirVenda: (produtoId: number) => void
  adicionarItemVenda: (produtoId: number) => void
  removerItemCarrinho: (produtoId: number) => void
  finalizarVenda: () => Promise<boolean>

  // Operações de CLIENTE
  clienteSelecionado: Cliente | null
  abrirCliente: (id: number) => void
  cadastrarCliente: (dados: Omit<Cliente, 'id'>) => Promise<boolean>
  atualizarCliente: (id: number, dados: Omit<Cliente, 'id'>) => Promise<boolean>
  excluirCliente: (id: number) => Promise<boolean>

  // Operações de FUNCIONARIO
  cadastrarAtendente: (dados: Omit<Funcionario, 'id'>) => Promise<{ success: boolean; message?: string }>
  atualizarAtendente: (id: number, dados: Omit<Funcionario, 'id'>) => Promise<{ success: boolean; message?: string }>
  excluirAtendente: (id: number) => Promise<{ success: boolean; message?: string }>
}

const BrechoContext = createContext<BrechoContextType | undefined>(undefined)

export const BrechoProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [bancoInicial] = useState(() => emptyStore())
  const vendaEmProcessamento = useRef(false)

  const [usuarioLogado, setUsuarioLogado] = useState<Funcionario | null>(null)
  const [paginaAtual, setPaginaAtual] = useState<PaginaApp>('inicio')

  const [categorias, setCategorias] = useState<Categoria[]>(bancoInicial.CATEGORIA)
  const [doacoes, setDoacoes] = useState<Doacao[]>(bancoInicial.DOACAO)
  const [produtos, setProdutos] = useState<Produto[]>(bancoInicial.PRODUTO)
  const [triagens, setTriagens] = useState<Triagem[]>(bancoInicial.TRIAGEM)
  const [clientes, setClientes] = useState<Cliente[]>(bancoInicial.CLIENTE)
  const [atendentes, setAtendentes] = useState<Funcionario[]>(bancoInicial.FUNCIONARIO)
  const [vendas, setVendas] = useState<Venda[]>(bancoInicial.VENDA)
  const [itensVenda, setItensVenda] = useState<ItemVenda[]>(bancoInicial.ITEM_VENDA)
  const [pagamentos, setPagamentos] = useState<Pagamento[]>(bancoInicial.PAGAMENTO)

  const [clienteSelecionado, setClienteSelecionado] = useState<Cliente | null>(null)
  const [carrinhoIds, setCarrinhoIds] = useState<number[]>([])
  const [precosNegociados, setPrecosNegociados] = useState<Record<number, number>>({})
  const [valorFinalNegociado, setValorFinalNegociado] = useState<number | null>(null)
  const [modoClienteAtual, setModoClienteAtual] = useState<'cadastrado' | 'avulso'>('cadastrado')
  const [clienteSelecionadoId, setClienteSelecionadoId] = useState<number | null>(null)
  const [clienteAvulsoNome, setClienteAvulsoNome] = useState('')
  const [clienteAvulsoNumero, setClienteAvulsoNumero] = useState('')
  const [formaPagamento, setFormaPagamento] = useState<string>('Pix')

  const [filtroProdutoTexto, setFiltroProdutoTexto] = useState('')
  const [filtroProdutoCategoriaId, setFiltroProdutoCategoriaId] = useState<number | null>(null)

  const [notificacoes, setNotificacoes] = useState<NotificacaoSistema[]>([])
  const [resumoUltimaVenda, setResumoUltimaVenda] = useState<ResumoVendaConcluida | null>(null)

  const mostrarNotificacao = (
    titulo: string,
    tipo: 'sucesso' | 'aviso' | 'erro' = 'sucesso',
    detalhe?: string
  ) => {
    const id = Date.now() + Math.floor(Math.random() * 1000)
    setNotificacoes(prev => [...prev, { id, titulo, detalhe, tipo }])
    setTimeout(() => {
      setNotificacoes(prev => prev.filter(n => n.id !== id))
    }, 4500)
  }

  const fecharNotificacao = (id: number) => {
    setNotificacoes(prev => prev.filter(n => n.id !== id))
  }

  const fecharResumoVenda = () => {
    setResumoUltimaVenda(null)
  }

  const mutationBusy = useRef(false)
  const pendingSale = useRef<{key:string;body:any}|null>(null)
  const refresh = async (user = usuarioLogado) => {
    if (!user) return
    const data = await loadStore(isGestor(user))
    setCategorias(data.CATEGORIA);setClientes(data.CLIENTE);setProdutos(data.PRODUTO)
    setDoacoes(data.DOACAO);setTriagens(data.TRIAGEM);setAtendentes(data.FUNCIONARIO.length?data.FUNCIONARIO:[user])
    setVendas(data.VENDA);setItensVenda(data.ITEM_VENDA);setPagamentos(data.PAGAMENTO)
  }
  const mutate = async (work:()=>Promise<unknown>):Promise<boolean> => {
    if(mutationBusy.current)return false
    mutationBusy.current=true
    try { await work(); mostrarNotificacao('Registro salvo no banco.'); try {await refresh()} catch(e){mostrarNotificacao('Salvo, mas não foi possível atualizar a lista.','aviso')} return true }
    catch(e){mostrarNotificacao(e instanceof Error?e.message:'Não foi possível salvar.','erro');return false}
    finally{mutationBusy.current=false}
  }
  useEffect(() => {
    if (!usuarioLogado) return
    const update = async () => {
      try {
        if (paginaAtual === 'cliente-detalhe' && clienteSelecionado) {
          const data = await loadSales(clienteSelecionado.id)
          setVendas(data.VENDA); setItensVenda(data.ITEM_VENDA); setPagamentos(data.PAGAMENTO)
        } else {
          await refresh()
        }
      } catch (e) { mostrarNotificacao(e instanceof Error ? e.message : 'Não foi possível atualizar.', 'erro') }
    }
    window.addEventListener('focus', update)
    return () => window.removeEventListener('focus', update)
  }, [usuarioLogado, paginaAtual, clienteSelecionado])

  const obterNomeCategoria = (categoria_id: number | null): string => {
    if (categoria_id === null) return 'Sem categoria'
    const c = categorias.find(cat => cat.id === categoria_id)
    return c ? c.nome : 'Sem categoria'
  }

  const login = async (u:string,s:string) => {
    try {const response=await api<any>('/auth/login','POST',{usuario:u,senha:s});configureSession(response.token,()=>{setUsuarioLogado(null);configureSession('',()=>{})});const user=staffRow(response.usuario);await refresh(user);setUsuarioLogado(user);setPaginaAtual('inicio');return {success:true}}
    catch(e){configureSession('',()=>{});return {success:false,error:e instanceof Error?e.message:'Falha ao entrar.'}}
  }

  const logout = () => {
    void api('/auth/logout','POST').catch(()=>{});configureSession('',()=>{});pendingSale.current=null
    setUsuarioLogado(null)
    setPaginaAtual('inicio')
    setCarrinhoIds([])
    setPrecosNegociados({})
    setValorFinalNegociado(null)
    setClienteSelecionadoId(null)
    setClienteAvulsoNome('')
    setClienteAvulsoNumero('')
    setResumoUltimaVenda(null)
    setNotificacoes([])
  }

  const go = (pag: PaginaApp) => {
    if ((pag === 'relatorios' || pag === 'atendentes') && !isGestor(usuarioLogado)) {
      mostrarNotificacao('Esta área é exclusiva do administrador.', 'aviso')
      return
    }
    if (pag === 'nova-venda' && /triagem/i.test(usuarioLogado?.cargo || '')) {
      mostrarNotificacao('Vendas são registradas pelo atendente ou administrador.', 'aviso')
      return
    }
    if ((pag === 'relatorios' || pag === 'inicio') && isGestor(usuarioLogado)) {
      void refresh().catch(e => mostrarNotificacao(e.message, 'erro'))
    }
    setPaginaAtual(pag)
    window.scrollTo(0, 0)
  }

  // 1. DOACAO + PRODUTO + TRIAGEM
  const receberDoacao = (dados:any) => mutate(()=>api('/doacoes','POST',{origem:dados.origem,observacao:dados.observacao,pecas:dados.pecas.map((p:any)=>({...p,estado:conditionCode(p.estado)}))}))

  const aprovarTriagem = (d:any) => mutate(()=>api('/triagens/'+serverId(d.triagem_id)+'/aprovar','POST',{categoriaId:serverId(d.categoria_id),preco:d.preco,localizacao:d.localizacao,observacao:d.observacao}))

  const reprovarTriagem = (id:number,observacao:string) => mutate(()=>api('/triagens/'+serverId(id)+'/descartar','POST',{observacao}))

  const reavaliarTriagem = (id:number) => mutate(()=>api('/triagens/'+serverId(id)+'/reavaliar','POST',{observacao:'Solicitada nova avaliação pela equipe.'}))

  const excluirTriagem = (id:number) => {mostrarNotificacao('Use Descartar para manter o histórico da peça.','aviso');return false}

  const cadastrarProduto = (dados: {
    categoria_id: number
    nome: string
    descricao: string
    tamanho: string
    marca: string
    estado: string
    preco: number
    localizacao: string
  }): boolean => {
    mostrarNotificacao('Registre a origem da peça em Doações e triagem.', 'aviso', 'Toda peça precisa passar pela avaliação antes da venda.')
    go('triagem')
    return false
  }

  const abrirVenda = (produtoId: number) => {
    const p = produtos.find(x => x.id === produtoId)
    if (!p || p.status !== 'disponivel') return

    vendaEmProcessamento.current = false
    setCarrinhoIds([p.id])
    setPrecosNegociados({ [p.id]: p.preco })
    setValorFinalNegociado(null)
    setModoClienteAtual('cadastrado')
    setClienteSelecionadoId(null)
    setClienteAvulsoNome('')
    setClienteAvulsoNumero('')
    setFormaPagamento('Pix')
    go('nova-venda')
  }

  const adicionarItemVenda = (produtoId: number) => {
    const p = produtos.find(x => x.id === produtoId)
    if (!p || p.status !== 'disponivel') return

    vendaEmProcessamento.current = false
    setCarrinhoIds(prev => (prev.includes(produtoId) ? prev : [...prev, produtoId]))
    setPrecosNegociados(prev => ({
      ...prev,
      [produtoId]: prev[produtoId] !== undefined ? prev[produtoId] : p.preco
    }))
    setValorFinalNegociado(null)
    mostrarNotificacao('Peça incluída na venda', 'sucesso', `${p.nome} foi adicionada à lista.`)
  }

  const removerItemCarrinho = (produtoId: number) => {
    const p = produtos.find(x => x.id === produtoId)
    setCarrinhoIds(prev => prev.filter(id => id !== produtoId))
    setPrecosNegociados(prev => {
      const next = { ...prev }
      delete next[produtoId]
      return next
    })
    setValorFinalNegociado(null)
    if (p) {
      mostrarNotificacao('Peça retirada da venda', 'aviso', `${p.nome} foi removida da lista.`)
    }
  }

  const alterarPrecoItemCarrinho = (produtoId: number, novoPreco: number) => {
    const valorSeguro = Number.isFinite(novoPreco) && novoPreco >= 0 ? novoPreco : 0
    setPrecosNegociados(prev => ({
      ...prev,
      [produtoId]: valorSeguro
    }))
    setValorFinalNegociado(null)
  }

  const finalizarVenda = async ():Promise<boolean> => {
    if(!usuarioLogado||!carrinhoIds.length)return false
    if(!pendingSale.current){
      const body:any={itens:carrinhoIds.map(id=>({produtoId:serverId(id),precoNegociado:precosNegociados[id]})),pagamento:({Pix:'PIX',Dinheiro:'DINHEIRO','Cartão':'CARTAO'} as any)[formaPagamento]}
      if(modoClienteAtual==='cadastrado'){if(!clienteSelecionadoId)return false;body.clienteId=serverId(clienteSelecionadoId)}
      else body.novoCliente={nome:clienteAvulsoNome,telefone:clienteAvulsoNumero,email:'',observacoes:''}
      if(valorFinalNegociado!==null)body.total=valorFinalNegociado
      pendingSale.current={key:crypto.randomUUID(),body}
    }
    return mutate(async()=>{
      let result:any
      try{result=await api<any>('/vendas','POST',pendingSale.current!.body,pendingSale.current!.key)}
      catch(e){if(e instanceof ApiError&&[400,403,404,409,422].includes(e.status))pendingSale.current=null;throw e}
      pendingSale.current=null
      setResumoUltimaVenda({vendaId:localId(result.id),clienteNome:clientes.find(c=>c.id===localId(result.customer_id))?.nome||clienteAvulsoNome,atendenteNome:usuarioLogado.nome,data:result.created_at,metodoPagamento:formaPagamento,valorTotal:Number(result.total),somaOriginal:result.itens.reduce((sum:number,i:any)=>sum+Number(i.original_price),0),itens:result.itens.map((i:any)=>({id:localId(i.product_id),nome:i.name,precoOriginal:Number(i.original_price),precoVendido:Number(i.unit_price)}))})
      setCarrinhoIds([]);setPrecosNegociados({});setValorFinalNegociado(null);setClienteSelecionadoId(null);go('produtos')
    })
  }

  const abrirCliente = (id:number) => {
    const customer=clientes.find(c=>c.id===id);if(!customer)return
    void loadSales(id).then(data=>{setVendas(data.VENDA);setItensVenda(data.ITEM_VENDA);setPagamentos(data.PAGAMENTO);setClienteSelecionado(customer);go('cliente-detalhe')}).catch(e=>mostrarNotificacao(e.message,'erro'))
  }

  const cadastrarCliente = (dados:Omit<Cliente,'id'>) => mutate(()=>api('/clientes','POST',dados))

  const atualizarCliente = (id:number,dados:Omit<Cliente,'id'>) => mutate(()=>api('/clientes/'+serverId(id),'PUT',dados))

  const excluirCliente = (id:number) => mutate(()=>api('/clientes/'+serverId(id)+'/arquivar','POST'))

  const staffData=(d:Omit<Funcionario,'id'>,ativo=true)=>({nome:d.nome,usuario:d.usuario,telefone:d.telefone,perfil:roleCode(d.cargo),ativo})
  const cadastrarAtendente = async(d:Omit<Funcionario,'id'>)=>({success:await mutate(()=>api('/equipe','POST',{dados:staffData(d),senha:d.senha_hash}))})
  const atualizarAtendente = async(id:number,d:Omit<Funcionario,'id'>)=>({success:await mutate(async()=>{await api('/equipe/'+serverId(id),'PUT',staffData(d));if(d.senha_hash)await api('/equipe/'+serverId(id)+'/senha','POST',{senha:d.senha_hash})})})
  const excluirAtendente = async(id:number)=>({success:await mutate(()=>api('/equipe/'+serverId(id),'PUT',staffData(atendentes.find(a=>a.id===id)!,false)))})

  return (
    <BrechoContext.Provider
      value={{
        usuarioLogado,
        login,
        logout,
        paginaAtual,
        go,
        notificacoes,
        mostrarNotificacao,
        fecharNotificacao,
        resumoUltimaVenda,
        fecharResumoVenda,
        categorias,
        doacoes,
        produtos,
        triagens,
        clientes,
        atendentes,
        vendas,
        itensVenda,
        pagamentos,
        obterNomeCategoria,
        receberDoacao,
        aprovarTriagem,
        reprovarTriagem,
        reavaliarTriagem,
        excluirTriagem,
        carrinhoIds,
        precosNegociados,
        valorFinalNegociado,
        setValorFinalNegociado,
        alterarPrecoItemCarrinho,
        modoClienteAtual,
        setModoClienteAtual,
        clienteSelecionadoId,
        setClienteSelecionadoId,
        clienteAvulsoNome,
        setClienteAvulsoNome,
        clienteAvulsoNumero,
        setClienteAvulsoNumero,
        formaPagamento,
        setFormaPagamento,
        filtroProdutoTexto,
        setFiltroProdutoTexto,
        filtroProdutoCategoriaId,
        setFiltroProdutoCategoriaId,
        cadastrarProduto,
        abrirVenda,
        adicionarItemVenda,
        removerItemCarrinho,
        finalizarVenda,
        clienteSelecionado,
        abrirCliente,
        cadastrarCliente,
        atualizarCliente,
        excluirCliente,
        cadastrarAtendente,
        atualizarAtendente,
        excluirAtendente
      }}
    >
      {children}
    </BrechoContext.Provider>
  )
}

export const useBrecho = () => {
  const ctx = useContext(BrechoContext)
  if (!ctx) throw new Error('useBrecho must be used within BrechoProvider')
  return ctx
}
