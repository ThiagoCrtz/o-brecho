export type Role = 'ADMINISTRADOR' | 'ATENDENTE' | 'TRIAGEM'
export interface Actor { id: string; nome: string; role: Role }
export class ApiError extends Error {
  constructor(public status: number, message: string) { super(message) }
}
// Vazio em desenvolvimento (o proxy do Vite encaminha /api para localhost:8080).
// Em producao, defina VITE_API_BASE com a URL publica da API.
const base = (import.meta.env.VITE_API_BASE ?? '').replace(/\/+$/, '')
let token = ''
let onExpired = () => {}
export function configureSession(value: string, expired: () => void) { token = value; onExpired = expired }
export async function api<T>(path: string, method = 'GET', body?: unknown, key?: string): Promise<T> {
  const headers: Record<string,string> = {}
  if(token) headers.Authorization = 'Bearer ' + token
  if(body !== undefined) headers['Content-Type'] = 'application/json'
  if(key) headers['Idempotency-Key'] = key
  let response: Response
  try {
    response = await fetch(base + '/api' + path, {method, headers, body:body === undefined ? undefined : JSON.stringify(body), signal:AbortSignal.timeout(20000)})
  } catch {
    throw new ApiError(0, 'Não foi possível confirmar a resposta. Confira a conexão e tente novamente. Na venda, confirme novamente a mesma venda: a chave de proteção será mantida para evitar duplicação.')
  }
  if(!response.ok) {
    const problem = await response.json().catch(() => ({}))
    if(response.status === 401 && path !== '/auth/login') onExpired()
    throw new ApiError(response.status, problem.detail || (response.status === 401 ? 'Usuário ou senha inválidos.' : 'Não foi possível concluir a operação.'))
  }
  if(response.status === 204) return undefined as T
  return response.json()
}
