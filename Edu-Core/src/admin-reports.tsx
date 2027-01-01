import { useEffect, useMemo, useState } from 'react'
import { Download, FileSpreadsheet, RefreshCw } from 'lucide-react'
import { api, authToken } from './lib/api'
import { useArabic } from './lib/language'

const TYPES = [
  ['ALL', 'All request types', 'كل أنواع الطلبات'],
  ['CATALOGUE_ORDER', 'Catalogue orders', 'طلبات الكتالوج'],
  ['CUSTOM_MANUFACTURING_RFQ', 'Custom RFQs', 'طلبات التصنيع المخصص'],
  ['GENERAL_INQUIRY', 'Client inquiries', 'استفسارات العملاء'],
  ['EDUCATIONAL_NEED', 'Educational needs', 'الاحتياجات التعليمية'],
  ['PARTNERSHIP_INQUIRY', 'Partnership inquiries', 'استفسارات الشراكة'],
  ['QUOTATIONS', 'Quotations', 'عروض الأسعار'],
]

export function AdminReports() {
  const ar = useArabic(), msg = (en: string, arabic: string) => ar ? arabic : en
  const [kind, setKind] = useState('ALL')
  const [status, setStatus] = useState('')
  const [customer, setCustomer] = useState('')
  const [category, setCategory] = useState('')
  const [from, setFrom] = useState('')
  const [to, setTo] = useState('')
  const [rows, setRows] = useState<any[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  async function load() {
    setLoading(true); setError(''); setNotice('')
    if (authToken.isDemo()) { setRows([]); setLoading(false); return }
    try {
      const selectedTypes = (kind === 'ALL' ? TYPES.slice(1).map(item => item[0]) : [kind]).filter(type => type !== 'QUOTATIONS')
      const grouped = await Promise.all(selectedTypes.map(async type => {
        const all: any[] = []
        let page = 0, totalPages = 1
        do {
          const result: any = await api.admin.requests({ page, size: 100, type, status: status || undefined })
          all.push(...(result?.content || [])); totalPages = Math.max(1, Number(result?.totalPages || 1)); page++
        } while (page < totalPages && page < 100)
        return all
      }))
      let records = grouped.flat()
      if (kind === 'ALL' || kind === 'QUOTATIONS') {
        const requestRows: any[] = []
        let page = 0, totalPages = 1
        do { const result: any = await api.admin.requests({ page, size: 100 }); requestRows.push(...(result?.content || [])); totalPages = Math.max(1, Number(result?.totalPages || 1)); page++ } while (page < totalPages && page < 100)
        const quotations = (await Promise.all(requestRows.map(async request => {
          const quotes = await api.admin.requestQuotations(request.id).catch(() => [])
          return quotes.map((quote: any) => ({ ...quote, requestType: 'QUOTATION', contactName: request.contactName, contactEmail: request.contactEmail, contactPhone: request.contactPhone, organization: request.organization, requestReference: request.referenceNumber }))
        }))).flat()
        if (kind === 'QUOTATIONS') records = quotations
        else records.push(...quotations)
      }
      setRows(status ? records.filter(row => row.status === status) : records)
    } catch (cause) { setRows([]); setError(cause instanceof Error ? cause.message : 'Unable to load report records.') }
    finally { setLoading(false) }
  }
  useEffect(() => { void load() }, [])

  const filtered = useMemo(() => rows.filter(row => {
    const q = customer.toLowerCase().trim()
    if (q && !`${row.contactName || ''} ${row.contactEmail || ''} ${row.organization || ''}`.toLowerCase().includes(q)) return false
    const c = category.toLowerCase().trim()
    const product = row.product || {}
    if (c && !`${row.category || ''} ${row.categoryName || ''} ${row.categoryId || ''} ${row.productCategory || ''} ${product.categoryName || ''} ${product.category?.nameEn || ''} ${product.category?.nameAr || ''} ${product.categoryId || ''}`.toLowerCase().includes(c)) return false
    const created = String(row.createdAt || '').slice(0, 10)
    if (from && (!created || created < from)) return false
    if (to && (!created || created > to)) return false
    return true
  }), [rows, customer, category, from, to])

  function exportCsv() {
    if (!filtered.length) { setNotice(msg('There are no rows to export.', 'لا توجد سجلات لتصديرها.')); return }
    const columns = ['referenceNumber', 'requestReference', 'quotationNumber', 'requestType', 'status', 'contactName', 'contactEmail', 'contactPhone', 'organization', 'city', 'country', 'totalAmount', 'currency', 'validUntil', 'createdAt', 'updatedAt']
    const escape = (value: unknown) => `"${String(value ?? '').replaceAll('"', '""').replaceAll('\r', ' ').replaceAll('\n', ' ')}"`
    const csv = [columns.join(','), ...filtered.map(row => columns.map(key => escape(row[key])).join(','))].join('\r\n')
    const blob = new Blob([`\uFEFF${csv}`], { type: 'text/csv;charset=utf-8' })
    const url = URL.createObjectURL(blob), anchor = document.createElement('a')
    anchor.href = url; anchor.download = `educore-requests-${new Date().toISOString().slice(0, 10)}.csv`; anchor.click(); URL.revokeObjectURL(url)
    setNotice(msg(`CSV exported with ${filtered.length} rows.`, `تم تصدير ${filtered.length} سجلًا بصيغة CSV.`))
  }

  return <><div className="admin-title"><div><div className="eyebrow">EDUCORE OPERATIONS</div><h1>{msg('Reports & export', 'التقارير والتصدير')}</h1><p>{msg('Filter request records and export the current results.', 'صفِّ سجلات الطلبات وصدّر النتائج الحالية.')}</p></div></div>
    {authToken.isDemo() && <div className="demo-banner">{msg('Interface preview · API is not connected · no records are stored', 'معاينة الواجهة · الـ API غير متصل · لا توجد سجلات محفوظة')}</div>}
    {notice && <div className="admin-notice" role="status">{notice}</div>}
    {error && <div className="inline-error" role="alert">{error}<button className="button button-outline" onClick={() => void load()}>{msg('Try again', 'أعد المحاولة')}</button></div>}
    <section className="admin-panel reports-panel"><div className="report-filter-grid">
      <label>{msg('Request type', 'نوع الطلب')}<select value={kind} onChange={e => setKind(e.target.value)}>{TYPES.map(([value, en, arabic]) => <option key={value} value={value}>{ar ? arabic : en}</option>)}</select></label>
      <label>{msg('Status', 'الحالة')}<input value={status} onChange={e => setStatus(e.target.value)} placeholder={msg('Optional status code', 'رمز الحالة (اختياري)')}/></label>
      <label>{msg('Customer or organization', 'العميل أو المؤسسة')}<input value={customer} onChange={e => setCustomer(e.target.value)} placeholder={msg('Search by name or email', 'ابحث بالاسم أو البريد')}/></label>
      <label>{msg('Product category', 'فئة المنتج')}<input value={category} onChange={e => setCategory(e.target.value)} placeholder={msg('Category name or ID', 'اسم الفئة أو رقمها')}/></label>
      <label>{msg('From', 'من')}<input type="date" value={from} onChange={e => setFrom(e.target.value)}/></label>
      <label>{msg('To', 'إلى')}<input type="date" value={to} onChange={e => setTo(e.target.value)}/></label>
    </div><div className="report-actions"><span>{loading ? msg('Loading records…', 'جارٍ تحميل السجلات…') : msg(`${filtered.length} matching records`, `${filtered.length} سجلًا مطابقًا`)}</span><div><button className="button button-outline" onClick={() => void load()} disabled={loading}><RefreshCw size={15}/>{msg('Refresh', 'تحديث')}</button><button className="button button-blue" onClick={exportCsv} disabled={loading}><Download size={15}/>{msg('Export CSV', 'تصدير CSV')}</button></div></div>
    {loading ? <div className="admin-skeleton"><i/><i/><i/></div> : filtered.length ? <div className="admin-table-wrap"><table><thead><tr><th>{msg('Reference', 'الرقم المرجعي')}</th><th>{msg('Type', 'النوع')}</th><th>{msg('Customer', 'العميل')}</th><th>{msg('Status', 'الحالة')}</th><th>{msg('Created', 'تاريخ الإنشاء')}</th></tr></thead><tbody>{filtered.slice(0, 100).map((row, index) => <tr key={row.id ?? index}><td>{row.referenceNumber || '—'}</td><td>{String(row.requestType || '—').replaceAll('_', ' ')}</td><td>{row.contactName || '—'}</td><td><span className="status-pill">{String(row.status || '—').replaceAll('_', ' ')}</span></td><td>{row.createdAt ? new Date(row.createdAt).toLocaleDateString(ar ? 'ar-JO' : 'en-US') : '—'}</td></tr>)}</tbody></table></div> : <div className="admin-empty"><FileSpreadsheet/><b>{msg('No records match these filters', 'لا توجد سجلات تطابق عوامل التصفية')}</b><span>{msg('Try another date range or request type.', 'جرّب نطاقًا زمنيًا أو نوع طلب مختلفًا.')}</span></div>}
    </section><p className="fineprint report-note">{msg('The provided API documents request data but no XLSX export route. CSV is generated in this browser from records your account can access.', 'توثّق ملفات الـ API بيانات الطلبات دون مسار تصدير XLSX. يُنشأ CSV في المتصفح من السجلات المتاحة لحسابك.')}</p>
  </>
}
