/**
 * HTTP boundary for the EduCore client. UI code imports these operations instead
 * of assembling URLs or authorization headers. Set VITE_API_BASE_URL in .env.
 */
const API_BASE = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')
const USE_DEV_PROXY = import.meta.env.DEV && !API_BASE

export class ApiError extends Error {
  constructor(message: string, readonly status: number, readonly fieldErrors?: Record<string,string>) {
    super(message); this.name = 'ApiError'
  }
}

let accessToken: string | null = typeof window !== 'undefined' ? window.sessionStorage.getItem('educore-access-token') : null
let activeRole: string | null = typeof window !== 'undefined' ? window.sessionStorage.getItem('educore-role') : null
export const authToken = {
  set(value: string | null, role?: string) { accessToken = value; activeRole=role||null; if(value) window.sessionStorage.setItem('educore-access-token',value); else window.sessionStorage.removeItem('educore-access-token'); if(role)window.sessionStorage.setItem('educore-role',role);else window.sessionStorage.removeItem('educore-role') },
  clear() { accessToken = null; activeRole=null; window.sessionStorage.removeItem('educore-access-token');window.sessionStorage.removeItem('educore-role') },
  get() { return accessToken },
  role() { return activeRole },
  isDemo() { return accessToken === 'demo-preview' },
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  if (!API_BASE && !USE_DEV_PROXY) throw new ApiError('API base URL is not configured. Set VITE_API_BASE_URL to connect the backend.', 0)
  const headers = new Headers(init.headers)
  if (init.body && !(init.body instanceof FormData)) headers.set('Content-Type', 'application/json')
  if (accessToken) headers.set('Authorization', `Bearer ${accessToken}`)
  const response = await fetch(`${API_BASE}${path}`, { ...init, headers })
  if (response.status === 204) return undefined as T
  const body = await response.json().catch(() => null)
  if (!response.ok) {
    if (response.status === 401 && accessToken && accessToken !== 'demo-preview') {
      authToken.clear()
      if (typeof window !== 'undefined') window.dispatchEvent(new Event('educore:session-expired'))
    }
    throw new ApiError(body?.message || `Request failed (${response.status})`, response.status, body?.fieldErrors)
  }
  return body as T
}
const query = (params: Record<string,string|number|undefined>) => {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key,value]) => value !== undefined && value !== '' && search.set(key,String(value)))
  return search.size ? `?${search}` : ''
}
const json = (method: string, body?: unknown): RequestInit => ({ method, body: body === undefined ? undefined : JSON.stringify(body) })

export const api = {
  isConfigured: () => Boolean(API_BASE) || USE_DEV_PROXY,
  login: (email:string,password:string) => request<{accessToken:string;expiresIn:number;admin:{id:number;name:string;email:string;role:'SUPER_ADMIN'|'EDITOR'}}>(`/api/auth/login`,json('POST',{email,password})),
  products: (params:Record<string,string|number|undefined> = {}) => request<any>(`/api/products${query(params)}`),
  product: (slug:string) => request<any>(`/api/products/slug/${encodeURIComponent(slug)}`),
  categories: () => request<any[]>('/api/categories'),
  createRequest: (body:Record<string,unknown>) => request<any>('/api/requests',json('POST',body)),
  trackRequest: (body:{referenceNumber:string;email?:string;phone?:string}) => request<any>('/api/requests/track',json('POST',body)),
  faqs: () => request<any[]>('/api/faqs'),
  cmsPage: (key:string,locale:'en'|'ar') => request<any>(`/api/cms/pages/${encodeURIComponent(key)}?locale=${locale}`),
  cmsPages: (locale:'en'|'ar') => request<any[]>(`/api/cms/pages?locale=${locale}`),
  createAttachment: (requestId:number|string,file:File) => { const body = new FormData(); body.set('requestId',String(requestId)); body.set('file',file); return request<any>('/api/admin/attachments',{method:'POST',body}) },
  caseStudies: () => request<any[]>('/api/case-studies'),
  caseStudy: (id:string|number) => request<any>(`/api/case-studies/${encodeURIComponent(String(id))}`),
  impactMetrics: (caseStudyId?:number) => request<any[]>(`/api/impact-metrics${query({caseStudyId})}`),
  admin: {
    dashboard: () => request<any>('/api/admin/dashboard'),
    products: (params:Record<string,string|number|undefined> = {}) => request<any>(`/api/admin/products${query(params)}`),
    product: (id:number|string) => request<any>(`/api/admin/products/${id}`),
    saveProduct: (data:unknown,id?:number|string) => request<any>(id?`/api/admin/products/${id}`:'/api/admin/products',json(id?'PUT':'POST',data)),
    hideProduct: (id:number|string) => request<void>(`/api/admin/products/${id}`,{method:'DELETE'}),
    addProductImage: (productId:number|string,data:unknown) => request<any>(`/api/admin/products/${productId}/images`,json('POST',data)),
    updateProductImage: (imageId:number|string,data:unknown) => request<any>(`/api/admin/products/images/${imageId}`,json('PUT',data)),
    deleteProductImage: (imageId:number|string) => request<void>(`/api/admin/products/images/${imageId}`,{method:'DELETE'}),
    category: (id:number|string) => request<any>(`/api/admin/categories/${id}`),
    saveCategory: (data:unknown,id?:number|string) => request<any>(id?`/api/admin/categories/${id}`:'/api/admin/categories',json(id?'PUT':'POST',data)),
    disableCategory: (id:number|string) => request<void>(`/api/admin/categories/${id}`,{method:'DELETE'}),
    requests: (params:Record<string,string|number|undefined> = {}) => request<any>(`/api/admin/requests${query(params)}`),
    request: (id:number|string) => request<any>(`/api/admin/requests/${id}`),
    updateRequest: (id:number|string,data:unknown) => request<any>(`/api/admin/requests/${id}`,json('PATCH',data)),
    createQuotation: (requestId:number|string,data:unknown) => request<any>(`/api/admin/requests/${requestId}/quotations`,json('POST',data)),
    requestQuotations: (requestId:number|string) => request<any[]>(`/api/admin/requests/${requestId}/quotations`),
    quotation: (id:number|string) => request<any>(`/api/admin/quotations/${id}`),
    updateQuotation: (id:number|string,data:unknown) => request<any>(`/api/admin/quotations/${id}`,json('PUT',data)),
    clients: (params:Record<string,string|number|undefined> = {}) => request<any>(`/api/admin/clients${query(params)}`),
    client: (id:number|string) => request<any>(`/api/admin/clients/${id}`),
    saveClient: (data:unknown,id?:number|string) => request<any>(id?`/api/admin/clients/${id}`:'/api/admin/clients',json(id?'PUT':'POST',data)),
    users: (params:Record<string,string|number|undefined> = {}) => request<any>(`/api/admin/users${query(params)}`),
    user: (id:number|string) => request<any>(`/api/admin/users/${id}`),
    saveUser: (data:unknown,id?:number|string) => request<any>(id?`/api/admin/users/${id}`:'/api/admin/users',json(id?'PUT':'POST',data)),
    changeMyPassword: (currentPassword:string,newPassword:string) => request<void>('/api/admin/users/me/password',json('PATCH',{currentPassword,newPassword})),
    disableUser: (id:number|string) => request<void>(`/api/admin/users/${id}`,{method:'DELETE'}),
    cmsPage: (key:string,locale:'en'|'ar') => request<any>(`/api/admin/cms/pages/${encodeURIComponent(key)}?locale=${locale}`),
    saveCmsPage: (data:unknown) => request<any>('/api/admin/cms/pages',json('PUT',data)),
    faqs: () => request<any[]>('/api/admin/faqs'),
    createFaq: (data:unknown) => request<any>('/api/admin/faqs',json('POST',data)),
    updateFaq: (id:number|string,data:unknown) => request<any>(`/api/admin/faqs/${id}`,json('PUT',data)),
    deleteFaq: (id:number|string) => request<void>(`/api/admin/faqs/${id}`,{method:'DELETE'}),
    caseStudies: () => request<any[]>('/api/admin/case-studies'),
    saveCaseStudy: (data:unknown,id?:number|string) => request<any>(id?`/api/admin/case-studies/${id}`:'/api/admin/case-studies',json(id?'PUT':'POST',data)),
    hideCaseStudy: (id:number|string) => request<void>(`/api/admin/case-studies/${id}`,{method:'DELETE'}),
    impactMetrics: (caseStudyId:number|string) => request<any[]>(`/api/admin/case-studies/${caseStudyId}/impact-metrics`),
    saveImpactMetric: (data:unknown,id?:number|string) => request<any>(id?`/api/admin/impact-metrics/${id}`:'/api/admin/impact-metrics',json(id?'PUT':'POST',data)),
    option: (productId:number|string,data:unknown) => request<any>(`/api/admin/products/${productId}/options`,json('POST',data)),
    updateOption: (id:number|string,data:unknown) => request<any>(`/api/admin/products/options/${id}`,json('PUT',data)),
    deleteOption: (id:number|string) => request<void>(`/api/admin/products/options/${id}`,{method:'DELETE'}),
    settings: () => request<any[]>('/api/admin/settings'),
    setting: (key:string) => request<any>(`/api/admin/settings/${encodeURIComponent(key)}`),
    saveSetting: (data:unknown) => request<any>('/api/admin/settings',json('PUT',data)),
    auditLogs: (params:Record<string,string|number|undefined> = {}) => request<any>(`/api/admin/audit-logs${query(params)}`),
    auditLogsForAdmin: (adminId:number|string,params:Record<string,string|number|undefined> = {}) => request<any>(`/api/admin/audit-logs/admins/${adminId}${query(params)}`),
    notifications: (unreadOnly=false) => request<any[]>(`/api/admin/notifications${query({unreadOnly:String(unreadOnly)})}`),
    markNotification: (id:number|string,read:boolean) => request<any>(`/api/admin/notifications/${id}`,json('PATCH',{read})),
    attachments: (requestId:number|string) => request<any[]>(`/api/admin/attachments/requests/${requestId}`),
    deleteAttachment: (id:number|string) => request<void>(`/api/admin/attachments/${id}`,{method:'DELETE'}),
  },
}
