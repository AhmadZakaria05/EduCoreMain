import { useEffect, useMemo, useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowRight, Plus, Trash2 } from 'lucide-react'
import { api, authToken } from './lib/api'
import { useArabic } from './lib/language'

type QuoteItem = { descriptionEn: string; descriptionAr: string; quantity: number; unitPrice: number }
const blankItem = (): QuoteItem => ({ descriptionEn: '', descriptionAr: '', quantity: 1, unitPrice: 0 })

export function AdminQuotationEditor({ requestId, quotationId }: { requestId?: number; quotationId?: number }) {
  const ar = useArabic(), msg = (en: string, arabic: string) => ar ? arabic : en
  const navigate = useNavigate()
  const [items, setItems] = useState<QuoteItem[]>([blankItem()])
  const [number, setNumber] = useState('')
  const [validUntil, setValidUntil] = useState('')
  const [currency, setCurrency] = useState('')
  const [designFee, setDesignFee] = useState('0')
  const [termsEn, setTermsEn] = useState('')
  const [termsAr, setTermsAr] = useState('')
  const [status, setStatus] = useState('DRAFT')
  const [loading, setLoading] = useState(Boolean(quotationId))
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  useEffect(() => {
    if (!quotationId) return
    api.admin.quotation(quotationId).then((quote: any) => {
      setNumber(quote.quotationNumber || ''); setValidUntil(String(quote.validUntil || '').slice(0, 10)); setCurrency(quote.currency || '')
      setDesignFee(String(quote.designFee ?? 0)); setTermsEn(quote.termsEn || ''); setTermsAr(quote.termsAr || ''); setStatus(quote.status || 'DRAFT')
      setItems(quote.items?.length ? quote.items.map((item: any) => ({ descriptionEn: item.descriptionEn || '', descriptionAr: item.descriptionAr || '', quantity: Number(item.quantity || 1), unitPrice: Number(item.unitPrice || 0) })) : [blankItem()])
    }).catch(cause => setError(cause instanceof Error ? cause.message : 'Could not load this quotation.')).finally(() => setLoading(false))
  }, [quotationId])

  const subtotal = useMemo(() => items.reduce((sum, item) => sum + item.quantity * item.unitPrice, 0), [items])
  const total = subtotal + Number(designFee || 0)
  function update(index: number, key: keyof QuoteItem, value: string | number) { setItems(current => current.map((item, i) => i === index ? { ...item, [key]: value } : item)) }

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); setBusy(true); setError(''); setNotice('')
    if (!requestId && !quotationId) { setError(msg('A request is required to create a quotation.', 'يلزم تحديد طلب لإنشاء عرض سعر.')); setBusy(false); return }
    if (items.some(item => !item.descriptionEn.trim() || !item.descriptionAr.trim() || !Number.isFinite(item.quantity) || item.quantity < 1 || !Number.isFinite(item.unitPrice) || item.unitPrice < 0) || !Number.isFinite(Number(designFee)) || Number(designFee) < 0) { setError(msg('Each line needs descriptions in both languages, a positive quantity, and a valid price. Design fee cannot be negative.', 'يحتاج كل بند إلى وصف باللغتين وكمية موجبة وسعر صحيح. لا يجوز أن تكون رسوم التصميم سالبة.')); setBusy(false); return }
    if (!/^[A-Z]{3}$/.test(currency.toUpperCase())) { setError(msg('Enter a 3-letter currency code.', 'أدخل رمز عملة من ثلاثة أحرف.')); setBusy(false); return }
    const payload = { ...(quotationId ? {} : { quotationNumber: number }), status, validUntil, currency: currency.toUpperCase(), termsEn, termsAr, designFee: Number(designFee || 0), items }
    if (authToken.isDemo()) { setNotice(msg('Preview only: no quotation was saved or sent.', 'معاينة فقط: لم يُحفظ عرض السعر أو يُرسل.')); setBusy(false); return }
    try {
      if (quotationId) await api.admin.updateQuotation(quotationId, payload)
      else await api.admin.createQuotation(requestId!, payload)
      setNotice(msg('Quotation saved.', 'تم حفظ عرض السعر.'))
      navigate('/admin/quotations')
    } catch (cause) { setError(cause instanceof Error ? cause.message : msg('Unable to save quotation.', 'تعذر حفظ عرض السعر.')) }
    finally { setBusy(false) }
  }

  return <><div className="admin-title"><div><div className="eyebrow">{msg('QUOTATIONS', 'عروض الأسعار')}</div><h1>{quotationId ? msg('Edit quotation', 'تعديل عرض السعر') : msg('Create quotation', 'إنشاء عرض سعر')}</h1><p>{msg('Add bilingual items and clear validity and terms.', 'أضف البنود باللغتين وحدد الصلاحية والشروط.')}</p></div><Link to="/admin/quotations" className="button button-outline">{msg('Back to quotations', 'العودة إلى عروض الأسعار')}</Link></div>
    {authToken.isDemo() && <div className="demo-banner">{msg('Interface preview · quotation actions do not save or send anything', 'معاينة الواجهة · لا تحفظ إجراءات عرض السعر شيئًا ولا ترسله')}</div>}{error && <div className="inline-error" role="alert">{error}</div>}{notice && <div className="success-box" role="status">{notice}</div>}
    {loading ? <div className="admin-skeleton"><i/><i/><i/></div> : <form className="quotation-form" onSubmit={save}><div className="quotation-fields"><label>{msg('Quotation number', 'رقم عرض السعر')}<input value={number} onChange={event => setNumber(event.target.value)} maxLength={80} required/></label><label>{msg('Valid until', 'صالح حتى')}<input type="date" value={validUntil} onChange={event => setValidUntil(event.target.value)} required/></label><label>{msg('Currency code', 'رمز العملة')}<input value={currency} onChange={event => setCurrency(event.target.value.toUpperCase())} maxLength={3} pattern="[A-Z]{3}" required/></label><label>{msg('Design fee', 'رسوم التصميم')}<input type="number" min="0" step="0.01" value={designFee} onChange={event => setDesignFee(event.target.value)}/></label><label>{msg('Quotation status', 'حالة عرض السعر')}<select value={status} onChange={event => setStatus(event.target.value)}>{['DRAFT','SENT','ACCEPTED','REVISION_REQUESTED','EXPIRED'].map(value => <option key={value}>{value}</option>)}</select></label></div>
      <div className="quotation-items-head"><h2>{msg('Quotation items', 'بنود عرض السعر')}</h2><button type="button" className="button button-outline" onClick={() => setItems(current => [...current, blankItem()])}><Plus size={15}/>{msg('Add item', 'إضافة بند')}</button></div>
      {items.map((item, index) => <section className="quotation-item" key={index}><div className="quotation-item-top"><b>{msg('Item', 'البند')} {index + 1}</b><button type="button" disabled={items.length === 1} onClick={() => setItems(current => current.filter((_, i) => i !== index))} aria-label={msg('Remove item', 'حذف البند')}><Trash2 size={15}/></button></div><label>{msg('Description (English)', 'الوصف (إنجليزي)')}<textarea rows={2} value={item.descriptionEn} onChange={event => update(index, 'descriptionEn', event.target.value)} required/></label><label>{msg('الوصف (العربية)', 'الوصف (العربية)')}<textarea rows={2} dir="rtl" value={item.descriptionAr} onChange={event => update(index, 'descriptionAr', event.target.value)} required/></label><label>{msg('Quantity', 'الكمية')}<input type="number" min="1" step="1" value={item.quantity} onChange={event => update(index, 'quantity', Number(event.target.value))} required/></label><label>{msg('Unit price', 'سعر الوحدة')}<input type="number" min="0" step="0.01" value={item.unitPrice} onChange={event => update(index, 'unitPrice', Number(event.target.value))} required/></label><strong>{msg('Line total', 'إجمالي البند')}: {currency || '—'} {(item.quantity * item.unitPrice).toFixed(2)}</strong></section>)}
      <div className="quotation-totals"><span>{msg('Subtotal', 'المجموع الفرعي')}: {currency || '—'} {subtotal.toFixed(2)}</span><span>{msg('Design fee', 'رسوم التصميم')}: {currency || '—'} {Number(designFee || 0).toFixed(2)}</span><b>{msg('Total', 'الإجمالي')}: {currency || '—'} {total.toFixed(2)}</b></div><label>{msg('Terms (English)', 'الشروط (إنجليزي)')}<textarea rows={3} value={termsEn} onChange={event => setTermsEn(event.target.value)}/></label><label>{msg('الشروط (العربية)', 'الشروط (العربية)')}<textarea rows={3} dir="rtl" value={termsAr} onChange={event => setTermsAr(event.target.value)}/></label><button disabled={busy} className="button button-blue">{busy ? msg('Saving…','جارٍ الحفظ…') : msg('Save quotation','حفظ عرض السعر')}<ArrowRight size={16}/></button></form>}
  </>
}
