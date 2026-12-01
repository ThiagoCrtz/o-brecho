import { api } from './api'
import type { BrechoSchemaStore } from '../repositories/BrechoDatabase'

// IDs numéricos são apenas chaves da interface. Toda requisição usa o UUID original.
const ids = new Map<string, number>()
const uuids = new Map<number, string>()
export function localId(uuid: string): number {
  if (!ids.has(uuid)) { const id = ids.size + 1; ids.set(uuid, id); uuids.set(id, uuid) }
  return ids.get(uuid)!
}
export function serverId(id: number): string {
  const uuid = uuids.get(id)
  if (!uuid) throw new Error('Registro não encontrado. Atualize a página.')
  return uuid
}
export const emptyStore = (): BrechoSchemaStore => ({CLIENTE:[],FUNCIONARIO:[],CATEGORIA:[],DOACAO:[],PRODUTO:[],TRIAGEM:[],VENDA:[],ITEM_VENDA:[],PAGAMENTO:[]})
export async function allPages(path: string): Promise<any[]> {
  const rows: any[] = []
  for (let page = 0; ; page++) {
    const next = await api<any[]>(`${path}${path.includes('?')?'&':'?'}pagina=${page}&tamanho=100`)
    rows.push(...next)
    if (next.length < 100) return rows
  }
}
export const roleName = (role: string) => ({ADMINISTRADOR:'Administrador',ATENDENTE:'Atendente',TRIAGEM:'Responsável pela Triagem'}[role] || role)
export const roleCode = (cargo: string) => /admin|gestor/i.test(cargo)?'ADMINISTRADOR':/triagem/i.test(cargo)?'TRIAGEM':'ATENDENTE'
export const conditionCode = (estado: string) => ({Novo:'NOVO',Bom:'BOM',Regular:'REGULAR','Para reparo':'PARA_REPARO'}[estado] || estado)
export const period = () => { const now=new Date(); const end=now.toISOString().slice(0,10); const start=new Date(now); start.setFullYear(start.getFullYear()-9); return `inicio=${start.toISOString().slice(0,10)}&fim=${end}` }
export function staffRow(x:any) { return {id:localId(x.id),nome:x.name||x.nome,cargo:roleName(x.role),telefone:x.phone||'',usuario:x.username||'',senha_hash:''} }
export async function loadSales(customer?:number) {
  const rows=await allPages('/vendas?'+period()+(customer?'&clienteId='+serverId(customer):''))
  const details=[]
  for(const row of rows) details.push(await api<any>('/vendas/'+row.id))
  return {
    VENDA:details.map(s=>({id:localId(s.id),cliente_id:localId(s.customer_id),funcionario_id:localId(s.staff_id),data:s.created_at,valor_total:Number(s.total)})),
    ITEM_VENDA:details.flatMap(s=>s.itens.map((i:any)=>({id:localId(s.id+':'+i.product_id),venda_id:localId(s.id),produto_id:localId(i.product_id),quantidade:1,preco_unitario:Number(i.unit_price),subtotal:Number(i.unit_price)}))),
    PAGAMENTO:details.map(s=>({id:localId(s.id),venda_id:localId(s.id),metodo:({PIX:'Pix',DINHEIRO:'Dinheiro',CARTAO:'Cartão'} as any)[s.method],valor:Number(s.total),data:s.created_at}))
  }
}
export async function loadStore(admin:boolean):Promise<BrechoSchemaStore> {
  const [categories,customers,products,donations,staff]=await Promise.all([api<any[]>('/categorias'),allPages('/clientes'),allPages('/produtos'),allPages('/doacoes'),admin?allPages('/equipe'):Promise.resolve([])])
  const sales=admin?await loadSales():{VENDA:[],ITEM_VENDA:[],PAGAMENTO:[]}
  return {...sales,
    CATEGORIA:categories.map(x=>({id:localId(x.id),nome:x.name,descricao:x.description})),
    CLIENTE:customers.map(x=>({id:localId(x.id),nome:x.name,telefone:x.phone||'',email:x.email||'',observacoes:x.notes||''})),
    FUNCIONARIO:staff.filter(x=>x.active).map(staffRow),
    DOACAO:donations.map(x=>({id:localId(x.id),origem:x.origin,observacao:x.notes,data_recebimento:x.received_at})),
    PRODUTO:products.map(x=>({id:localId(x.id),categoria_id:x.category_id?localId(x.category_id):null,nome:x.name,descricao:x.description,tamanho:x.size,marca:x.brand,estado:({NOVO:'Novo',BOM:'Bom',REGULAR:'Regular',PARA_REPARO:'Para reparo'} as any)[x.condition],preco:Number(x.price),status:({PENDENTE:'aguardando_triagem',DISPONIVEL:'disponivel',DESCARTADO:'reprovado',VENDIDO:'vendido'} as any)[x.status],localizacao:x.location})),
    TRIAGEM:products.map(x=>{const donation=donations.find(d=>d.id===x.donation_id);return {id:localId(x.id),produto_id:localId(x.id),doacao_id:localId(x.donation_id),funcionario_id:donation?localId(donation.received_by):0,data_triagem:donation?.received_at||'',status:x.status==='PENDENTE'?'Pendente':x.status==='DESCARTADO'?'Reprovado':'Aprovado',observacao:x.notes}})
  }
}
