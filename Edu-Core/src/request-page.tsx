import { useMemo, useState, type FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { ArrowRight, ArrowUpRight, Check, FileText, UploadCloud, X } from 'lucide-react'
import { useArabic } from './lib/language'
import { api, ApiError } from './lib/api'

type Path = 'CATALOGUE_ORDER' | 'CUSTOM_MANUFACTURING_RFQ' | 'GENERAL_INQUIRY' | 'EDUCATIONAL_NEED' | 'PARTNERSHIP_INQUIRY'
const MAX_FILE_SIZE = 10 * 1024 * 1024
const MAX_FILES = 5
const ACCEPTED = '.pdf,.png,.jpg,.jpeg,.stl,.step,.stp,.obj,.dxf,.3mf,.zip'
const paths: Record<Path, { en: string; ar: string; hintEn: string; hintAr: string }> = {
  CATALOGUE_ORDER: { en: 'Catalogue product order', ar: 'طلب منتج من الكتالوج', hintEn: 'Ask about an approved EduCore catalogue item.', hintAr: 'استفسر عن منتج معتمد من كتالوج EduCore.' },
  CUSTOM_MANUFACTURING_RFQ: { en: 'Custom design & manufacturing', ar: 'تصميم وتصنيع مخصص', hintEn: 'Bring a new design, part, or product idea.', hintAr: 'شاركنا تصميمًا أو قطعة أو فكرة منتج.' },
  GENERAL_INQUIRY: { en: 'General inquiry', ar: 'استفسار عام', hintEn: 'Ask a question about EduCore or our work.', hintAr: 'اسأل عن EduCore أو خدماتها.' },
  EDUCATIONAL_NEED: { en: 'Educational need', ar: 'احتياج تعليمي', hintEn: 'Share a classroom or learning challenge.', hintAr: 'شارك تحديًا صفيًا أو احتياجًا تعليميًا.' },
  PARTNERSHIP_INQUIRY: { en: 'Partnership inquiry', ar: 'استفسار شراكة', hintEn: 'Explore sponsorship or institutional collaboration.', hintAr: 'استكشف الرعاية أو التعاون المؤسسي.' },
}

export function RequestPage() {
  const [search] = useSearchParams()
  const ar = useArabic()
  const initial = search.get('type') as Path | null
  const validInitial = initial && initial in paths ? initial : null
  const initialProductName = search.get('productName') || ''
  const initialQuantity = search.get('quantity') || ''
  const initialProductId = search.get('productId') || ''
  const initialOptions = search.get('selectedOptions') || ''
  const [type, setType] = useState<Path | null>(validInitial)
  const [step, setStep] = useState(validInitial ? 1 : 0)
  const [review, setReview] = useState<Record<string, string>>({})
  const [formValues, setFormValues] = useState<Record<string, string>>({})
  const [files, setFiles] = useState<File[]>([])
  const [fileError, setFileError] = useState('')
  const [complete, setComplete] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState('')
  const [referenceNumber, setReferenceNumber] = useState('')
  const title = (key: Path) => ar ? paths[key].ar : paths[key].en
  const pathKeys = useMemo(() => Object.keys(paths) as Path[], [])
  const msg = (en: string, arabic: string) => ar ? arabic : en

  function attach(incoming: FileList | null) {
    if (!incoming) return
    const next = Array.from(incoming)
    const allowed = next.filter(file => /\.(pdf|png|jpe?g|stl|step|stp|obj|dxf|3mf|zip)$/i.test(file.name))
    const invalidType = next.find(file => !allowed.includes(file))
    if (invalidType) { setFileError(msg(`${invalidType.name} has an unsupported file type.`, `نوع الملف ${invalidType.name} غير مدعوم.`)); return }
    const invalid = allowed.find(file => file.size > MAX_FILE_SIZE)
    if (invalid) { setFileError(msg(`${invalid.name} is over the 10 MB limit.`, `حجم الملف ${invalid.name} يتجاوز الحد 10 ميغابايت.`)); return }
    const combined = [...files, ...allowed].filter((file, index, all) => all.findIndex(other => other.name === file.name && other.size === file.size) === index)
    if (combined.length > MAX_FILES) { setFileError(msg(`Choose up to ${MAX_FILES} files.`, `يمكنك اختيار ${MAX_FILES} ملفات كحد أقصى.`)); return }
    setFileError('')
    setFiles(combined)
  }

  function reviewForm(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const values: Record<string, string> = {}
    new FormData(event.currentTarget).forEach((value, key) => { if (typeof value === 'string' && value) values[key] = value })
    setFormValues(values)
    values.requestPath = type ? title(type) : ''
    values.attachments = files.map(file => file.name).join(', ')
    setReview(values)
    setStep(2)
  }

  function backToEdit() { setComplete(false); setSubmitError(''); setStep(1) }
  function choosePath(key: Path) { setType(key); setFormValues({}); setReview({}); setFiles([]); setFileError(''); setSubmitError(''); setComplete(false); setStep(1) }

  async function submitRequest() {
    if (!type || submitting) return
    if (files.length) {
      setSubmitError(msg('The backend currently accepts attachments only from the authenticated admin area. Remove the files to submit this request, then share them with the EduCore team separately.', 'يقبل الباك إند المرفقات حاليًا من لوحة الإدارة الموثقة فقط. احذف الملفات لإرسال الطلب، ثم شاركها مع فريق EduCore بشكل منفصل.'))
      return
    }
    setSubmitting(true)
    setSubmitError('')
    const gradeContext = [formValues.gradeLevel && `Grade / age group: ${formValues.gradeLevel}`, formValues.subject && `Subject: ${formValues.subject}`].filter(Boolean).join('\n')
    const details = [formValues.technicalBrief, gradeContext].filter(Boolean).join('\n\n')
    const selectedOptions = type === 'CATALOGUE_ORDER' ? {
      productNameOrLink: formValues.product || initialProductName || undefined,
      options: formValues.selectedOptions || undefined,
    } : undefined
    const productId = formValues.productId || initialProductId
    try {
      const result = await api.createRequest({
        requestType: type,
        contactName: formValues.contactName,
        contactEmail: formValues.contactEmail,
        contactPhone: formValues.contactPhone,
        organization: formValues.organization || undefined,
        city: formValues.city || undefined,
        country: formValues.country || undefined,
        organizationType: formValues.organizationType || undefined,
        quantity: formValues.quantity ? Number(formValues.quantity) : undefined,
        targetDeadline: formValues.targetDeadline || undefined,
        description: formValues.description,
        selectedOptionsJson: selectedOptions ? JSON.stringify(selectedOptions) : undefined,
        technicalBrief: details || undefined,
        productId: productId ? Number(productId) : undefined,
        privacyConsent: formValues.privacyConsent === 'on',
        sourcePage: window.location.pathname,
      })
      setReferenceNumber(result.referenceNumber || '')
      setComplete(true)
    } catch (cause) {
      const apiError = cause instanceof ApiError ? cause : null
      const fieldErrors = apiError?.fieldErrors ? Object.entries(apiError.fieldErrors).map(([key, value]) => `${key}: ${value}`).join(' · ') : ''
      setSubmitError(fieldErrors || (cause instanceof Error ? cause.message : msg('Could not submit the request. Please try again.', 'تعذر إرسال الطلب. حاول مرة أخرى.')))
    } finally {
      setSubmitting(false)
    }
  }

  return <main className="wrap page">
    <div className="eyebrow">{msg('LET’S GET IT MOVING', 'لنبدأ بالخطوة التالية')}</div>
    <div className="catalogue-heading"><h1>{ar ? <>شاركنا<br/><em>ما الذي تفكر به.</em></> : <>Tell us what<br/><em>you have in mind.</em></>}</h1><p>{msg('Choose the path closest to what you need. We’ll help you find the right next step.', 'اختر المسار الأقرب لاحتياجك، وسنساعدك في تحديد الخطوة التالية.')}</p></div>
    <div className="stepper" aria-label={msg('Request steps', 'خطوات الطلب')}><span className={step >= 0 ? 'current' : ''}>01 <b>{msg('Choose a path', 'اختر المسار')}</b></span><i/><span className={step >= 1 ? 'current' : ''}>02 <b>{msg('Project details', 'تفاصيل الطلب')}</b></span><i/><span className={step >= 2 ? 'current' : ''}>03 <b>{msg('Review', 'مراجعة')}</b></span></div>
    {step === 0 && <div className="request-paths">{pathKeys.map((key, index) => <button className="request-path" key={key} onClick={() => choosePath(key)}><small>0{index + 1}</small><b>{title(key)}</b><span>{ar ? paths[key].hintAr : paths[key].hintEn}</span><ArrowUpRight size={18}/></button>)}</div>}
    {step === 1 && type && <form className="request-form" onSubmit={reviewForm}>
      <div className="form-wide form-heading"><button type="button" className="back-button" onClick={() => setStep(0)}>{msg('← Change path', '← تغيير المسار')}</button><b>{title(type)}</b></div>{type === 'CATALOGUE_ORDER' && initialProductId && <input type="hidden" name="productId" value={initialProductId}/>}
      <label>{msg('Full name', 'الاسم الكامل')}<input name="contactName" autoComplete="name" defaultValue={formValues.contactName} required maxLength={160}/></label>
      <label>{msg('Email', 'البريد الإلكتروني')}<input name="contactEmail" type="email" autoComplete="email" defaultValue={formValues.contactEmail} required maxLength={254}/></label>
      <label>{msg('Phone', 'الهاتف')}<input name="contactPhone" type="tel" autoComplete="tel" defaultValue={formValues.contactPhone} required maxLength={40} pattern="\+?[0-9() .-]{7,30}" title={msg('Enter a valid phone number.', 'أدخل رقم هاتف صالحًا.')}/></label>
      <label>{msg('Organization', 'المؤسسة')}<input name="organization" defaultValue={formValues.organization} maxLength={180}/></label>
      {type === 'CATALOGUE_ORDER' && <><label>{msg('Product name or link', 'اسم المنتج أو رابطه')}<input name="product" defaultValue={formValues.product || initialProductName} required maxLength={200}/></label><label>{msg('Quantity', 'الكمية')}<input name="quantity" type="number" min="1" step="1" defaultValue={formValues.quantity || initialQuantity || '1'} required/></label><label className="form-wide">{msg('Approved options or personalization', 'الخيارات أو التخصيص المطلوب')}<textarea name="selectedOptions" rows={3} defaultValue={formValues.selectedOptions || initialOptions} maxLength={1200}/></label></>}
      {type === 'CUSTOM_MANUFACTURING_RFQ' && <><label>{msg('Requested quantity', 'الكمية المطلوبة')}<input name="quantity" type="number" min="1" step="1" defaultValue={formValues.quantity}/></label><label>{msg('Target date (optional)', 'التاريخ المستهدف (اختياري)')}<input name="targetDeadline" type="date" defaultValue={formValues.targetDeadline}/></label></>}
      {type === 'EDUCATIONAL_NEED' && <><label>{msg('Organization type', 'نوع المؤسسة')}<select name="organizationType" defaultValue={formValues.organizationType || ''} required><option value="">{msg('Choose one', 'اختر')}</option><option value="SCHOOL">{msg('School', 'مدرسة')}</option><option value="NGO">NGO / منظمة غير حكومية</option><option value="UNIVERSITY">{msg('University', 'جامعة')}</option><option value="OTHER">{msg('Other', 'أخرى')}</option></select></label><label>{msg('Grade or learner age group', 'الصف أو الفئة العمرية')}<input name="gradeLevel" defaultValue={formValues.gradeLevel} maxLength={100}/></label><label>{msg('Subject or learning area', 'المادة أو المجال التعليمي')}<input name="subject" defaultValue={formValues.subject} maxLength={140}/></label><label>{msg('City', 'المدينة')}<input name="city" defaultValue={formValues.city} maxLength={120}/></label></>}
      {type === 'PARTNERSHIP_INQUIRY' && <label>{msg('Organization type', 'نوع المؤسسة')}<select name="organizationType" defaultValue={formValues.organizationType || ''} required><option value="">{msg('Choose one', 'اختر')}</option><option value="COMPANY">{msg('Company', 'شركة')}</option><option value="NGO">NGO / منظمة غير حكومية</option><option value="SCHOOL">{msg('Educational institution', 'مؤسسة تعليمية')}</option><option value="OTHER">{msg('Other', 'أخرى')}</option></select></label>}
      {type === 'GENERAL_INQUIRY' && <label>{msg('Inquiry topic', 'موضوع الاستفسار')}<select name="organizationType"><option value="GENERAL">{msg('General question', 'سؤال عام')}</option><option value="PRODUCTS">{msg('Products', 'المنتجات')}</option><option value="SERVICES">{msg('Services', 'الخدمات')}</option><option value="OTHER">{msg('Other', 'أخرى')}</option></select></label>}
      {(type === 'GENERAL_INQUIRY' || type === 'PARTNERSHIP_INQUIRY' || type === 'CUSTOM_MANUFACTURING_RFQ') && <><label>{msg('City', 'المدينة')}<input name="city" defaultValue={formValues.city} maxLength={120}/></label><label>{msg('Country', 'الدولة')}<input name="country" defaultValue={formValues.country} maxLength={120}/></label></>}
      <label className="form-wide">{type === 'EDUCATIONAL_NEED' ? msg('What learning challenge or need should be addressed?', 'ما الاحتياج أو التحدي التعليمي الذي تريد معالجته؟') : msg('Describe what you need and how it will be used', 'صف احتياجك وكيف سيُستخدم')}<textarea name="description" rows={5} defaultValue={formValues.description} required minLength={10} maxLength={3000}/></label>
      {(type === 'CUSTOM_MANUFACTURING_RFQ' || type === 'CATALOGUE_ORDER' || type === 'EDUCATIONAL_NEED' || type === 'PARTNERSHIP_INQUIRY') && <label className="form-wide">{msg('Technical details, constraints, or additional context', 'تفاصيل فنية أو قيود أو معلومات إضافية')}<textarea name="technicalBrief" rows={3} defaultValue={formValues.technicalBrief} maxLength={2000}/></label>}
      <section className="form-wide upload-box" onDragOver={event => event.preventDefault()} onDrop={event => { event.preventDefault(); attach(event.dataTransfer.files) }}><div className="upload-title"><UploadCloud size={20}/><div><b>{msg('Reference files', 'ملفات مرجعية')}</b><small>{msg('PDF, images, DXF, or common 3D formats · up to 10 MB each · 5 files max', 'PDF أو صور أو DXF أو صيغ ثلاثية الأبعاد · حتى 10 ميغابايت للملف · 5 ملفات كحد أقصى')}</small></div></div><label className="file-picker">{msg('Choose files', 'اختر ملفات')}<input type="file" multiple accept={ACCEPTED} onChange={event => { attach(event.currentTarget.files); event.currentTarget.value = '' }}/></label>{fileError && <p className="inline-error" role="alert">{fileError}</p>}{files.map((file, index) => <div className="file-row" key={`${file.name}-${file.size}`}><FileText size={16}/><span>{file.name} · {(file.size / 1024 / 1024).toFixed(2)} MB</span><button type="button" aria-label={msg(`Remove ${file.name}`, `حذف ${file.name}`)} onClick={() => setFiles(current => current.filter((_, i) => i !== index))}><X size={15}/></button></div>)}</section>
      <label className="form-wide consent"><input name="privacyConsent" type="checkbox" defaultChecked={formValues.privacyConsent === 'on'} required/> {msg('I have read and agree to the', 'قرأت وأوافق على')} <Link to="/privacy">{msg('privacy policy', 'سياسة الخصوصية')}</Link>.</label>
      <div className="form-wide"><button className="button button-blue">{msg('Review request', 'مراجعة الطلب')} <ArrowRight size={17}/></button></div>
    </form>}
    {step === 2 && !complete && <section className="review-card"><div className="review-head"><div><div className="eyebrow">{msg('CHECK BEFORE CONTINUING', 'تحقق من المعلومات')}</div><h2>{type ? title(type) : ''}</h2></div><button className="back-button" onClick={backToEdit}>{msg('Edit details', 'تعديل المعلومات')}</button></div><dl>{Object.entries(review).filter(([key]) => key !== 'privacyConsent').map(([key, value]) => <div key={key}><dt>{key.replace(/[A-Z]/g, ' $&')}</dt><dd>{value || '—'}</dd></div>)}</dl>{submitError && <div className="inline-error" role="alert">{submitError}</div>}<p className="fineprint">{msg('Your request will be sent securely to the EduCore team. Uploaded files are not sent because the current backend upload route requires an admin session.', 'سيُرسل طلبك بأمان إلى فريق EduCore. لن تُرسل الملفات المرفوعة لأن مسار رفع الملفات الحالي يتطلب جلسة مسؤول.')}</p><button className="button button-blue" disabled={submitting} onClick={() => void submitRequest()}>{submitting ? msg('Sending…', 'جارٍ الإرسال…') : msg('Submit request', 'إرسال الطلب')} <Check size={16}/></button></section>}
    {complete && <div className="success-box"><Check/><span>{msg('Your request was submitted successfully.', 'تم إرسال طلبك بنجاح.')}{referenceNumber && <> {msg('Reference:', 'الرقم المرجعي:')} <b>{referenceNumber}</b></>}</span><Link to="/track-order">{msg('Go to tracking', 'انتقل إلى التتبع')} <ArrowRight size={14}/></Link></div>}
  </main>
}
