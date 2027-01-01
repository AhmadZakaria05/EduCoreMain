import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { Activity, ArrowLeft, ArrowRight, ClipboardList, Eye, FilePlus2, RefreshCw, Search, ShieldAlert, X } from 'lucide-react'
import { api, authToken } from './lib/api'
import { useArabic } from './lib/language'

const REQUEST_STATUSES = ['NEW', 'UNDER_REVIEW', 'NEEDS_ADDITIONAL_INFO', 'PREPARING_QUOTE', 'QUOTE_SENT', 'AWAITING_CLIENT_APPROVAL', 'APPROVED', 'IN_PRODUCTION', 'READY_FOR_DELIVERY', 'COMPLETED', 'REJECTED', 'CANCELLED']
const OMIT = new Set(['descriptionEn', 'descriptionAr', 'updatedAt', 'options', 'images', 'statusHistory', 'attachments', 'specificationsEn', 'specificationsAr'])

type PageResult = { content?: any[]; totalPages?: number; totalElements?: number; number?: number }

export function AdminDataSection({ path, title }: { path: string; title: string }) {
  const ar = useArabic()
  const msg = (en: string, arabic: string) => ar ? arabic : en
  const localizedTitle = ar ? ({ Products: 'المنتجات', 'Catalogue Orders': 'طلبات الكتالوج', 'Custom RFQs': 'طلبات التصنيع المخصص', Quotations: 'عروض الأسعار', Clients: 'العملاء', CMS: 'إدارة المحتوى', 'Case Studies': 'دراسات الحالة', FAQs: 'الأسئلة الشائعة', 'Users & Roles': 'المستخدمون والصلاحيات', Reports: 'التقارير', 'Activity Logs': 'سجل النشاط', Settings: 'الإعدادات', 'Pricing Rules': 'قواعد التسعير' } as Record<string, string>)[title] || title : title
  const [page, setPage] = useState(0)
  const [pageCount, setPageCount] = useState(1)
  const [rows, setRows] = useState<any[]>([])
  const [keyword, setKeyword] = useState('')
  const [submittedKeyword, setSubmittedKeyword] = useState('')
  const [status, setStatus] = useState('')
  const [auditAdminId, setAuditAdminId] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [selected, setSelected] = useState<any | null>(null)
  const [detailLoading, setDetailLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [removingId, setRemovingId] = useState<number | string | null>(null)
  const [internalNote, setInternalNote] = useState('')
  const [clientFacingNote, setClientFacingNote] = useState('')
  const [requestDescription, setRequestDescription] = useState('')
  const [technicalBrief, setTechnicalBrief] = useState('')
  const [selectedOptionsJson, setSelectedOptionsJson] = useState('')
  const [requestQuantity, setRequestQuantity] = useState('')
  const [targetDeadline, setTargetDeadline] = useState('')
  const [assignedAdminId, setAssignedAdminId] = useState('')
  const [notice, setNotice] = useState('')
  const [attachmentBusy, setAttachmentBusy] = useState(false)

  const load = useCallback(async () => {
    setLoading(true); setError(''); setNotice('')
    if (authToken.isDemo()) { setRows([]); setPageCount(1); setLoading(false); return }
    try {
      const result: any = await loadSection(path, { page, status, keyword: submittedKeyword, adminId: auditAdminId })
      const content = Array.isArray(result) ? result : result?.content || []
      setRows(content)
      setPageCount(Math.max(1, Number(result?.totalPages || 1)))
    } catch (cause) {
      setRows([]); setError(cause instanceof Error ? cause.message : 'Could not load this section.')
    } finally { setLoading(false) }
  }, [path, page, status, submittedKeyword, auditAdminId])

  useEffect(() => { void load() }, [load])

  const tableRows = useMemo(() => {
    const localSearch = path.includes('faqs') || path.includes('case-studies') || path.includes('settings') || path.includes('cms') || path.includes('categories') || path.includes('products') || path.includes('users')
    const filtered = localSearch && submittedKeyword ? rows.filter(row => JSON.stringify(row).toLowerCase().includes(submittedKeyword.toLowerCase())) : rows
    return filtered.map(row => { const entries = Object.entries(row || {}).filter(([key, value]) => !OMIT.has(key) && typeof value !== 'object'); if (path.includes('activity-logs')) entries.sort(([a], [b]) => Number(b === 'createdAt') - Number(a === 'createdAt')); return { row, columns: entries.slice(0, 6) } })
  }, [rows, submittedKeyword, path])
  const isRequests = path.includes('requests') || path.includes('orders') || path.includes('custom-rfqs')
  const createTo = path === '/admin/products' ? '/admin/products/new' : path === '/admin/categories' ? '/admin/categories/new' : path === '/admin/faqs' ? '/admin/faqs/new' : path === '/admin/case-studies' ? '/admin/case-studies/new' : path === '/admin/users' ? '/admin/users/new' : path === '/admin/clients' ? '/admin/clients/new' : null

  if ((path.endsWith('/new') || /\/(categories|faqs|case-studies|users)\/\d+\/edit$/.test(path)) && !path.endsWith('/products/new')) return <AdminEntryEditor path={path} />

  async function openDetails(row: any) {
    setSelected(row); setDetailLoading(true)
    try {
      const full = isRequests && row.id ? await api.admin.request(row.id) : path.includes('clients') && row.id ? await api.admin.client(row.id) : path.includes('users') && row.id ? await api.admin.user(row.id) : row
      setSelected(full)
      if (isRequests) { setInternalNote(full.internalNote || ''); setClientFacingNote(full.clientFacingNote || ''); setRequestDescription(full.description || ''); setTechnicalBrief(full.technicalBrief || ''); setSelectedOptionsJson(full.selectedOptionsJson || ''); setRequestQuantity(full.quantity ? String(full.quantity) : ''); setTargetDeadline(String(full.targetDeadline || '').slice(0, 10)); setAssignedAdminId(full.assignedAdminId ? String(full.assignedAdminId) : '') }
    } catch (cause) { setNotice(cause instanceof Error ? cause.message : 'Full record details are unavailable.') }
    finally { setDetailLoading(false) }
  }

  async function updateStatus(nextStatus: string) {
    if (!selected?.id || !window.confirm(`Update ${selected.referenceNumber || 'request'} to ${nextStatus.replaceAll('_', ' ')}?`)) return
    setSaving(true); setNotice('')
    try {
      const updated = await api.admin.updateRequest(selected.id, { status: nextStatus })
      setSelected(updated); setNotice('Request status updated.'); await load()
    } catch (cause) { setNotice(cause instanceof Error ? cause.message : 'Could not update request status.') }
    finally { setSaving(false) }
  }

  async function saveRequestDetails() {
    if (!selected?.id) return
    setSaving(true); setNotice('')
    try {
      const updated = await api.admin.updateRequest(selected.id, { internalNote, clientFacingNote, description: requestDescription, technicalBrief, selectedOptionsJson, quantity: requestQuantity ? Number(requestQuantity) : undefined, targetDeadline: targetDeadline || undefined, assignedAdminId: assignedAdminId ? Number(assignedAdminId) : null })
      setSelected(updated); setNotice(msg('Request details saved.', 'تم حفظ تفاصيل الطلب.'))
    } catch (cause) { setNotice(cause instanceof Error ? cause.message : msg('Could not save request details.', 'تعذر حفظ تفاصيل الطلب.')) }
    finally { setSaving(false) }
  }

  async function uploadAttachment(file?: File) {
    if (!file || !selected?.id) return
    if (file.size > 10 * 1024 * 1024) { setNotice(msg('Attachment must be 10 MB or smaller.', 'يجب ألا يتجاوز حجم المرفق 10 ميغابايت.')); return }
    setAttachmentBusy(true); setNotice('')
    try { await api.createAttachment(selected.id, file); const attachments = await api.admin.attachments(selected.id); setSelected((current: any) => current ? { ...current, attachments } : current); setNotice(msg('Attachment uploaded.', 'تم رفع المرفق.')) }
    catch (cause) { setNotice(cause instanceof Error ? cause.message : msg('Could not upload attachment.', 'تعذر رفع المرفق.')) }
    finally { setAttachmentBusy(false) }
  }
  async function removeAttachment(file: any) {
    if (!window.confirm(msg(`Delete ${file.originalFileName || 'this attachment'}?`, `حذف ${file.originalFileName || 'هذا المرفق'}؟`))) return
    setAttachmentBusy(true)
    try { await api.admin.deleteAttachment(file.id); const attachments = await api.admin.attachments(selected.id); setSelected((current: any) => current ? { ...current, attachments } : current) }
    catch (cause) { setNotice(cause instanceof Error ? cause.message : msg('Could not delete attachment.', 'تعذر حذف المرفق.')) }
    finally { setAttachmentBusy(false) }
  }

  async function hideRecord(row: any) {
    const action = path.includes('products') ? 'hide this product' : path.includes('categories') ? 'disable this category' : path.includes('faqs') ? 'delete this FAQ entry' : path.includes('case-studies') ? 'hide this case study' : 'disable this admin account'
    if (!row?.id || !window.confirm(`Are you sure you want to ${action}?`)) return
    setRemovingId(row.id); setNotice('')
    try {
      if (path.includes('products')) await api.admin.hideProduct(row.id)
      else if (path.includes('faqs')) await api.admin.deleteFaq(row.id)
      else if (path.includes('case-studies')) await api.admin.hideCaseStudy(row.id)
      else if (path.includes('categories')) await api.admin.disableCategory(row.id)
      else if (path.includes('users')) {
        if (row.active === false) await api.admin.saveUser({ name: row.name, email: row.email, role: row.role, active: true }, row.id)
        else await api.admin.disableUser(row.id)
      }
      else return
      setNotice(`${title.replace(/s$/, '')} updated.`); setSelected(null); await load()
    } catch (cause) { setNotice(cause instanceof Error ? cause.message : `Could not ${action}.`) }
    finally { setRemovingId(null) }
  }

  function submitSearch(event: FormEvent) { event.preventDefault(); setPage(0); setSubmittedKeyword(keyword.trim()) }

  return <>
    <div className="admin-title"><div><div className="eyebrow">{msg('EDUCORE OPERATIONS', 'عمليات EDUCORE')}</div><h1>{localizedTitle}</h1><p>{msg(`Review and manage ${title.toLowerCase()}.`, `راجع وأدر ${localizedTitle}.`)}</p></div>{createTo && <Link to={createTo} className="button button-blue"><FilePlus2 size={16}/>{path.includes('products') ? msg('Add product', 'إضافة منتج') : path.includes('categories') ? msg('Add category', 'إضافة فئة') : msg(`Add ${title.toLowerCase().replace(/s$/, '')}`, `إضافة ${localizedTitle}`)}</Link>}</div>
    {authToken.isDemo() && <div className="demo-banner">{msg('Interface preview · API is not connected · no customer or admin records are stored', 'معاينة الواجهة · الـ API غير متصل · لا تُحفظ بيانات العملاء أو الإدارة')}</div>}
    {notice && <div className="admin-notice" role="status">{notice}<button onClick={() => setNotice('')} aria-label="Dismiss"><X size={15}/></button></div>}
    <section className="admin-panel admin-data-panel">
      <div className="admin-tools"><form className="admin-search" onSubmit={submitSearch}><Search size={16}/><input aria-label={`${msg('Search', 'ابحث')} ${localizedTitle}`} value={keyword} onChange={e => setKeyword(e.target.value)} placeholder={`${msg('Search', 'ابحث')} ${localizedTitle.toLowerCase()}…`}/><button type="submit">{msg('Search', 'بحث')}</button></form>{isRequests && <label className="admin-filter">{msg('Status', 'الحالة')}<select value={status} onChange={e => { setPage(0); setStatus(e.target.value) }}><option value="">{msg('All statuses', 'كل الحالات')}</option>{REQUEST_STATUSES.map(item => <option key={item} value={item}>{item.replaceAll('_', ' ')}</option>)}</select></label>}{path.includes('activity-logs')&&<label className="admin-filter">{msg('Admin ID', 'رقم المسؤول')}<input type="number" min="1" value={auditAdminId} onChange={e=>setAuditAdminId(e.target.value)} placeholder={msg('All admins','كل المسؤولين')}/></label>}<button className="admin-refresh" onClick={() => void load()} disabled={loading}><RefreshCw size={15}/>{loading ? msg('Loading', 'جارٍ التحميل') : msg('Refresh', 'تحديث')}</button></div>
      {error && <div className="inline-error" role="alert"><ShieldAlert size={16}/>{error}<button className="button button-outline" onClick={() => void load()}>{msg('Try again', 'أعد المحاولة')}</button></div>}
      {loading ? <div className="admin-skeleton" aria-label={`${msg('Loading', 'جارٍ تحميل')} ${localizedTitle}`}><i/><i/><i/><i/></div> : tableRows.length ? <><div className="admin-table-wrap"><table><thead><tr>{tableRows[0]?.columns.map(([key]) => <th key={key}>{key.replace(/[A-Z]/g, ' $&').replace(/^./, c => c.toUpperCase())}</th>)}<th>{msg('Actions', 'الإجراءات')}</th></tr></thead><tbody>{tableRows.map(({ row, columns }, index) => <tr key={row.id ?? index}>{columns.map(([key, value]) => <td key={key}>{key === 'status' ? <span className="status-pill">{String(value).replaceAll('_', ' ')}</span> : String(value ?? '—')}</td>)}<td><div className="admin-row-actions"><button className="row-action" onClick={() => void openDetails(row)}><Eye size={14}/>{msg('Details', 'التفاصيل')}</button>{path.includes('products') && row.id && <Link className="row-action" to={`/admin/products/${row.id}/edit`}>{msg('Edit', 'تعديل')}</Link>}{path.includes('quotations') && row.id && <Link className="row-action" to={`/admin/quotations/${row.id}/edit`}>{msg('Edit', 'تعديل')}</Link>}{path.includes('clients') && row.id && <Link className="row-action" to={`/admin/clients/${row.id}/edit`}>{msg('Edit', 'تعديل')}</Link>}{path.includes('cms') && row.pageKey && <Link className="row-action" to={`/admin/cms/${encodeURIComponent(row.pageKey)}/edit`}>{msg('Edit content', 'تحرير المحتوى')}</Link>}{(path.includes('categories') || path.includes('faqs') || path.includes('case-studies') || path.includes('users')) && row.id && <Link className="row-action" to={`${path}/${row.id}/edit`} state={row}>{msg('Edit', 'تعديل')}</Link>}{(path.includes('products') || path.includes('categories') || path.includes('faqs') || path.includes('case-studies') || path.includes('users')) && <button className="row-action row-danger" disabled={removingId===row.id} onClick={() => void hideRecord(row)}>{removingId===row.id?msg('Working…','جارٍ التنفيذ…'):path.includes('users')?(row.active===false?msg('Enable','تفعيل'):msg('Disable','تعطيل')):path.includes('faqs')?msg('Delete','حذف'):msg('Hide','إخفاء')}</button>}</div></td></tr>)}</tbody></table></div><div className="admin-pagination"><span>{msg(`${tableRows.length} shown · Page ${page + 1} of ${pageCount}`, `معروض ${tableRows.length} · الصفحة ${page + 1} من ${pageCount}`)}</span><div><button disabled={page <= 0 || loading} onClick={() => setPage(value => Math.max(0, value - 1))}><ArrowLeft size={14}/>{msg('Previous', 'السابق')}</button><button disabled={page + 1 >= pageCount || loading} onClick={() => setPage(value => value + 1)}>{msg('Next', 'التالي')}<ArrowRight size={14}/></button></div></div></> : <div className="admin-empty"><ClipboardList/><b>{error ? msg('Records could not be loaded', 'تعذر تحميل السجلات') : submittedKeyword ? msg('No matching records', 'لا توجد سجلات مطابقة') : emptyTitle(path, ar)}</b><span>{authToken.isDemo() ? msg('This interface preview contains no stored records.', 'لا تحتوي معاينة الواجهة على سجلات محفوظة.') : submittedKeyword ? msg('Try another search term or clear your filters.', 'جرّب عبارة أخرى أو امسح عوامل التصفية.') : msg('Records will appear here when they are available from the connected API.', 'ستظهر السجلات هنا عند توفرها من الـ API.')}</span>{submittedKeyword && <button onClick={() => { setKeyword(''); setSubmittedKeyword('') }}>{msg('Clear search', 'مسح البحث')}</button>}</div>}
    </section>
      {selected && <div className="admin-modal-backdrop" role="presentation" onMouseDown={event => { if (event.target === event.currentTarget) setSelected(null) }}>
        <section className="admin-detail-modal" role="dialog" aria-modal="true" aria-labelledby="admin-detail-title">
          <header><div><div className="eyebrow">RECORD DETAILS</div><h2 id="admin-detail-title">{selected.referenceNumber || selected.titleEn || selected.name || `${title} record`}</h2></div><button onClick={() => setSelected(null)} aria-label="Close details"><X/></button></header>
          {detailLoading ? <div className="admin-skeleton"><i/><i/><i/></div> : <>
            <div className="admin-detail-grid">{Object.entries(selected).filter(([key, value]) => !OMIT.has(key) && value !== null && typeof value !== 'object').map(([key, value]) => <div key={key}><small>{key.replace(/[A-Z]/g, ' $&')}</small><span>{String(value)}</span></div>)}</div>
            {selected.description && <div className="admin-detail-block"><b>{msg('Description', 'الوصف')}</b><p>{selected.description}</p></div>}
            {isRequests && <>
              <label className="admin-status-editor">{msg('Update request status', 'تحديث حالة الطلب')}<select value={selected.status || 'NEW'} disabled={saving} onChange={event => void updateStatus(event.target.value)}>{REQUEST_STATUSES.map(item => <option key={item} value={item}>{item.replaceAll('_', ' ')}</option>)}</select></label>
              <div className="request-admin-fields">
                <label>{msg('Quantity', 'الكمية')}<input type="number" min="1" value={requestQuantity} onChange={event => setRequestQuantity(event.target.value)}/></label>
                <label>{msg('Target deadline', 'التاريخ المستهدف')}<input type="date" value={targetDeadline} onChange={event => setTargetDeadline(event.target.value)}/></label>
                <label>{msg('Assigned staff ID', 'رقم الموظف المسؤول')}<input type="number" min="1" value={assignedAdminId} onChange={event => setAssignedAdminId(event.target.value)} placeholder={msg('Optional API user ID', 'رقم مستخدم API اختياري')}/></label>
                <label className="form-wide">{msg('Request description', 'وصف الطلب')}<textarea rows={3} value={requestDescription} onChange={event => setRequestDescription(event.target.value)}/></label>
                <label className="form-wide">{msg('Technical brief', 'الموجز الفني')}<textarea rows={3} value={technicalBrief} onChange={event => setTechnicalBrief(event.target.value)}/></label>
                <label className="form-wide">{msg('Selected options (JSON)', 'الخيارات المحددة (JSON)')}<textarea rows={3} value={selectedOptionsJson} onChange={event => setSelectedOptionsJson(event.target.value)}/></label>
                <label className="form-wide">{msg('Internal note', 'ملاحظة داخلية')}<textarea rows={2} value={internalNote} onChange={event => setInternalNote(event.target.value)}/></label>
                <label className="form-wide">{msg('Client-facing note', 'ملاحظة تظهر للعميل')}<textarea rows={2} value={clientFacingNote} onChange={event => setClientFacingNote(event.target.value)}/></label>
                <button className="button button-outline" disabled={saving} onClick={() => void saveRequestDetails()}>{msg('Save request details', 'حفظ تفاصيل الطلب')}</button>
              </div>
              <div className="request-history"><b>{msg('Attachments', 'المرفقات')}</b><label className="button button-outline">{attachmentBusy ? msg('Working…','جارٍ التنفيذ…') : msg('Upload attachment (max 10 MB)', 'رفع مرفق (10 ميغابايت كحد أقصى)')}<input type="file" hidden disabled={attachmentBusy} onChange={event => { void uploadAttachment(event.target.files?.[0]); event.currentTarget.value = '' }}/></label>
                {Array.isArray(selected.attachments) && selected.attachments.map((file: any) => <div key={file.id}><span>{file.originalFileName}</span><small>{file.mimeType} · {Math.ceil(Number(file.fileSize || 0) / 1024)} KB</small><button className="row-action row-danger" disabled={attachmentBusy} onClick={() => void removeAttachment(file)}>{msg('Delete', 'حذف')}</button></div>)}
                <small>{msg('The API supports upload and delete. A download endpoint is not documented.', 'يدعم الـ API الرفع والحذف، ولا يوثّق مسارًا للتنزيل.')}</small>
              </div>
              {Array.isArray(selected.statusHistory) && selected.statusHistory.length > 0 && <div className="request-history"><b>{msg('Status history', 'سجل الحالات')}</b>{selected.statusHistory.map((entry: any, index: number) => <div key={entry.id || index}><span>{String(entry.status || '').replaceAll('_', ' ')}</span><small>{entry.createdAt ? new Date(entry.createdAt).toLocaleString(ar ? 'ar-JO' : 'en-US') : ''}</small>{entry.clientFacingNote && <p>{entry.clientFacingNote}</p>}</div>)}</div>}
            </>}
            {isRequests && <Link className="button button-blue quotation-create-link" to={`/admin/requests/${selected.id}/quotation/new`}>{msg('Create quotation', 'إنشاء عرض سعر')}<ArrowRight size={15}/></Link>}
          </>}
          <footer><button className="button button-outline" onClick={() => setSelected(null)}>{msg('Close', 'إغلاق')}</button></footer>
        </section>
      </div>}
  </>
}

async function loadSection(path: string, params: { page: number; status: string; keyword: string; adminId: string }) {
  const query = { page: params.page, size: 25, status: params.status || undefined, keyword: params.keyword || undefined }
  if (path.includes('products') || path.includes('users')) {
    const fetchPage = path.includes('products') ? api.admin.products : api.admin.users
    if (!params.keyword) return fetchPage({ page: params.page, size: 25 })
    const first: any = await fetchPage({ page: 0, size: 100 })
    const all = [...(first?.content || [])]
    const pages = Math.min(Math.max(1, Number(first?.totalPages || 1)), 100)
    for (let page = 1; page < pages; page++) { const result: any = await fetchPage({ page, size: 100 }); all.push(...(result?.content || [])) }
    const filtered = all.filter(row => JSON.stringify(row).toLowerCase().includes(params.keyword.toLowerCase()))
    return { content: filtered.slice(params.page * 25, (params.page + 1) * 25), totalPages: Math.max(1, Math.ceil(filtered.length / 25)) }
  }
  if (path.includes('products')) return api.admin.products({ page: params.page, size: 25 })
  if (path.includes('categories')) return api.categories()
  if (path.includes('/admin/orders')) return api.admin.requests({ ...query, type: 'CATALOGUE_ORDER' })
  if (path.includes('custom-rfqs')) return api.admin.requests({ ...query, type: 'CUSTOM_MANUFACTURING_RFQ' })
  if (path.includes('requests')) return api.admin.requests(query)
  if (path.includes('clients')) return api.admin.clients({ page: params.page, size: 25, keyword: params.keyword || undefined })
  if (path.includes('faqs')) return api.admin.faqs()
  if (path.includes('case-studies')) return api.admin.caseStudies()
  if (path.includes('settings')) return api.admin.settings()
  if (path.includes('activity-logs')) return params.adminId ? api.admin.auditLogsForAdmin(params.adminId, { page: params.page, size: 25 }) : api.admin.auditLogs({ page: params.page, size: 25 })
  if (path.includes('cms')) return Promise.all(['home', 'about', 'services', 'impact', 'contact'].map(key => api.admin.cmsPage(key, 'en').catch(cause => { if ((cause as { status?: number })?.status === 404) return null; throw cause }))).then(rows => rows.filter(Boolean))
  if (path.includes('quotations')) {
    const requests: any[] = []; let page = 0, totalPages = 1
    do { const result: PageResult = await api.admin.requests({ page, size: 100 }); requests.push(...(result?.content || [])); totalPages = Math.max(1, Number(result?.totalPages || 1)); page++ } while (page < totalPages && page < 100)
    const all = await Promise.all(requests.map(request => api.admin.requestQuotations(request.id).catch(() => [])))
    return all.flat()
  }
  if (path.includes('pricing-rules')) throw new Error('Pricing-rule CRUD is not defined in API_DOCUMENTATION.md. Product option data exists, but the backend contract for rule management is missing.')
  if (path.includes('reports')) throw new Error('Report export endpoints are not defined in API_DOCUMENTATION.md. The frontend needs that backend contract before it can export real files.')
  return []
}

function emptyTitle(path: string, ar: boolean) {
  if (path.includes('products')) return ar ? 'لا توجد منتجات' : 'No products found'
  if (path.includes('orders')) return ar ? 'لا توجد طلبات' : 'No orders available'
  if (path.includes('quotations')) return ar ? 'لا توجد عروض أسعار' : 'No quotations available'
  if (path.includes('clients')) return ar ? 'لا يوجد عملاء' : 'No clients found'
  if (path.includes('case-studies')) return ar ? 'لا توجد دراسات حالة' : 'No case studies available'
  if (path.includes('faqs')) return ar ? 'لا توجد أسئلة شائعة' : 'No FAQ entries available'
  return ar ? 'لا توجد سجلات للعرض' : 'No records to show yet'
}

function AdminEntryEditor({ path }: { path: string }) {
  const navigate = useNavigate()
  const location = useLocation()
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const id = path.match(/\/(\d+)\/edit$/)?.[1]
  const [record, setRecord] = useState<any>(location.state || null)
  const [recordLoading, setRecordLoading] = useState(Boolean(id && !location.state))
  const isCategory = path.includes('categories')
  const isFaq = path.includes('faqs')
  const isCaseStudy = path.includes('case-studies')
  const section = isCategory ? 'Categories' : isFaq ? 'FAQs' : isCaseStudy ? 'Case Studies' : 'Users & Roles'
  const parent = isCategory ? '/admin/categories' : isFaq ? '/admin/faqs' : isCaseStudy ? '/admin/case-studies' : '/admin/users'
  useEffect(() => {
    if (!id || record) return
    const request = isCategory ? api.admin.category(id) : isFaq ? api.admin.faqs().then(rows => rows.find((row: any) => String(row.id) === id)) : isCaseStudy ? api.admin.caseStudies().then(rows => rows.find((row: any) => String(row.id) === id)) : api.admin.user(id)
    request.then(setRecord).catch(cause => setMessage(cause instanceof Error ? cause.message : 'Unable to load this record.')).finally(() => setRecordLoading(false))
  }, [id, isFaq, isCaseStudy, record])

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); setBusy(true); setMessage('')
    const form = new FormData(event.currentTarget)
    const value = (key: string) => String(form.get(key) || '')
    let payload: Record<string, unknown>
    if (isCategory) payload = { code: value('code'), nameEn: value('nameEn'), nameAr: value('nameAr'), descriptionEn: value('descriptionEn'), descriptionAr: value('descriptionAr'), slug: value('slug'), active: form.get('active') === 'on' }
    else if (isFaq) payload = { questionEn: value('questionEn'), questionAr: value('questionAr'), answerEn: value('answerEn'), answerAr: value('answerAr'), displayOrder: Number(value('displayOrder') || 0), published: form.get('published') === 'on' }
    else if (isCaseStudy) payload = { titleEn: value('titleEn'), titleAr: value('titleAr'), categoryTrack: value('categoryTrack'), backgroundEn: value('backgroundEn'), backgroundAr: value('backgroundAr'), identifiedNeedEn: value('identifiedNeedEn'), identifiedNeedAr: value('identifiedNeedAr'), solutionEn: value('solutionEn'), solutionAr: value('solutionAr'), educoreRoleEn: value('educoreRoleEn'), educoreRoleAr: value('educoreRoleAr'), verifiedEvidenceEn: value('evidenceEn'), verifiedEvidenceAr: value('evidenceAr'), limitationsNextStepsEn: value('nextStepsEn'), limitationsNextStepsAr: value('nextStepsAr'), status: value('status'), published: form.get('published') === 'on' }
    else { payload = { name: value('name'), email: value('email'), role: value('role'), active: form.get('active') === 'on' }; if (value('password')) payload.password = value('password') }
    if (authToken.isDemo()) { setMessage('Preview only: this record was not saved.'); setBusy(false); return }
    try {
      if (isCategory) await api.admin.saveCategory(payload, id)
      else if (isFaq) { if (id) await api.admin.updateFaq(id, payload); else await api.admin.createFaq(payload) }
      else if (isCaseStudy) await api.admin.saveCaseStudy(payload, id)
      else await api.admin.saveUser(payload, id)
      setMessage(`${section} record ${id ? 'updated' : 'created'}.`)
      navigate(parent)
    } catch (cause) { setMessage(cause instanceof Error ? cause.message : `Unable to create ${section.toLowerCase()} record.`) }
    finally { setBusy(false) }
  }

  return <><div className="admin-title"><div><div className="eyebrow">{section.toUpperCase()}</div><h1>{isCategory ? id ? 'Edit category' : 'Add category' : isFaq ? id ? 'Edit FAQ' : 'Add FAQ' : isCaseStudy ? id ? 'Edit case study' : 'New case study' : id ? 'Edit admin user' : 'Create admin user'}</h1><p>{isCategory ? 'Manage one of the four approved catalogue categories.' : isFaq ? 'Write a bilingual question and answer.' : isCaseStudy ? 'Add only documented project details and verified findings.' : 'Add a team account with the approved role.'}</p></div><Link to={parent} className="button button-outline">Back to {section}</Link></div>{authToken.isDemo() && <div className="demo-banner">Interface preview · this form does not save records</div>}{message && <div className={message.includes('Unable') ? 'inline-error' : 'success-box'} role="status">{message}</div>}{recordLoading && <div className="admin-skeleton"><i/><i/><i/></div>}
    {!recordLoading && <form className="editor-form" onSubmit={submit}>
      {isCategory && <><label>Category code<input name="code" defaultValue={record?.code} required pattern="[A-Z_]+" maxLength={80}/></label><label>URL slug<input name="slug" defaultValue={record?.slug} required pattern="[a-z0-9-]+" maxLength={120}/></label><label>Name (English)<input name="nameEn" defaultValue={record?.nameEn} required maxLength={160}/></label><label>الاسم (العربية)<input name="nameAr" defaultValue={record?.nameAr} dir="rtl" required maxLength={160}/></label><label className="form-wide">Description (English)<textarea name="descriptionEn" defaultValue={record?.descriptionEn} rows={3}/></label><label className="form-wide">الوصف (العربية)<textarea name="descriptionAr" defaultValue={record?.descriptionAr} dir="rtl" rows={3}/></label><label className="check-label"><input name="active" type="checkbox" defaultChecked={record?.active !== false}/>Active</label></>}
      {isFaq && <><label>Question (English)<input name="questionEn" defaultValue={record?.questionEn} required maxLength={300}/></label><label>السؤال (العربية)<input name="questionAr" defaultValue={record?.questionAr} dir="rtl" required maxLength={300}/></label><label className="form-wide">Answer (English)<textarea name="answerEn" defaultValue={record?.answerEn} rows={4} required maxLength={3000}/></label><label className="form-wide">الإجابة (العربية)<textarea name="answerAr" defaultValue={record?.answerAr} rows={4} dir="rtl" required maxLength={3000}/></label><label>Display order<input name="displayOrder" type="number" min="0" step="1" defaultValue={record?.displayOrder ?? 0}/></label><label className="check-label"><input name="published" type="checkbox" defaultChecked={Boolean(record?.published)}/>Publish</label></>}
      {isCaseStudy && <><label>Title (English)<input name="titleEn" defaultValue={record?.titleEn} required maxLength={240}/></label><label>العنوان (العربية)<input name="titleAr" defaultValue={record?.titleAr} dir="rtl" required maxLength={240}/></label><label>Category / track<select name="categoryTrack" defaultValue={record?.categoryTrack || 'EDUCATIONAL'} required><option value="COMMERCIAL">Commercial</option><option value="EDUCATIONAL">Educational</option><option value="SOCIAL_IMPACT">Social impact</option></select></label><label>Project status<select name="status" defaultValue={record?.status || 'PLANNED'}><option>PLANNED</option><option>IN_PROGRESS</option><option>COMPLETED</option><option>UNDER_EVALUATION</option></select></label>{[['background','Background'],['identifiedNeed','Identified need'],['solution','Solution developed'],['educoreRole',"EduCore's role"],['evidence','Verified evidence & findings'],['nextSteps','Limitations / next steps']].map(([key,label])=><div className="form-wide admin-bilingual-field" key={key}><b>{label}</b><label>{label} (English)<textarea name={`${key}En`} defaultValue={record?.[`${key}En`]} rows={3}/></label><label>{label} (العربية)<textarea name={`${key}Ar`} defaultValue={record?.[`${key}Ar`]} dir="rtl" rows={3}/></label></div>)}<label className="check-label"><input name="published" type="checkbox" defaultChecked={Boolean(record?.published)}/>Publish</label></>}
      {!isCategory && !isFaq && !isCaseStudy && <><label>Full name<input name="name" defaultValue={record?.name} autoComplete="name" required maxLength={160}/></label><label>Email<input name="email" defaultValue={record?.email} type="email" autoComplete="email" required maxLength={254}/></label><label>{id ? 'New password (leave blank to keep current)' : 'Temporary password'}<input name="password" type="password" autoComplete="new-password" minLength={12} required={!id}/></label><label>Role<select name="role" defaultValue={record?.role || 'EDITOR'} required><option value="EDITOR">Editor</option><option value="SUPER_ADMIN">Super Admin</option></select></label><label className="check-label"><input name="active" type="checkbox" defaultChecked={record?.active !== false}/>Account active</label></>}
      <div className="form-wide"><button disabled={busy} className="button button-blue">{busy ? 'Saving…' : id ? 'Save changes' : 'Save record'} <ArrowRight size={16}/></button></div>
    </form>}
  </>
}
