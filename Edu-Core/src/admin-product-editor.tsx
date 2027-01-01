import { useEffect, useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { ArrowRight, Plus, Trash2 } from 'lucide-react'
import { api, authToken } from './lib/api'
import { useArabic } from './lib/language'

type OptionDraft = { id?: number; nameEn: string; nameAr: string; type: string; allowedValuesJson: string; priceDelta: string; priceMultiplier: string; required: boolean; displayOrder: number }
const blankOption = (): OptionDraft => ({ nameEn: '', nameAr: '', type: 'SELECT', allowedValuesJson: '[]', priceDelta: '0', priceMultiplier: '1', required: false, displayOrder: 0 })

export function AdminProductEditor({ productId }: { productId?: number }) {
  const ar = useArabic(), msg = (en: string, arabic: string) => ar ? arabic : en
  const [categoryRows, setCategoryRows] = useState<any[]>([])
  const [options, setOptions] = useState<OptionDraft[]>([])
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const [loadingCategories, setLoadingCategories] = useState(true)
  const [product, setProduct] = useState<any>(null)
  const [loadingProduct, setLoadingProduct] = useState(Boolean(productId))
  const [primaryImage, setPrimaryImage] = useState<any>(null)
  const [galleryImages, setGalleryImages] = useState<any[]>([])
  const [deletedImageIds, setDeletedImageIds] = useState<number[]>([])
  const [originalOptionIds, setOriginalOptionIds] = useState<number[]>([])
  useEffect(() => {
    if (authToken.isDemo()) { setCategoryRows([
      { id: 'HOME_AND_LIFESTYLE', nameEn: 'Home & Lifestyle', nameAr: 'المنزل ونمط الحياة' },
      { id: 'GIFTS_AND_CORPORATE_PRODUCTS', nameEn: 'Gifts & Corporate Products', nameAr: 'الهدايا والمنتجات المؤسسية' },
      { id: 'EDUCATIONAL_AND_INTERACTIVE_TOOLS', nameEn: 'Educational & Interactive Tools', nameAr: 'الأدوات التعليمية والتفاعلية' },
      { id: 'FUNCTIONAL_AND_ENGINEERING_COMPONENTS', nameEn: 'Functional & Engineering Components', nameAr: 'القطع الوظيفية والهندسية' },
    ]); setLoadingCategories(false); return }
    api.categories().then(setCategoryRows).catch(cause => setMessage(cause instanceof Error ? cause.message : 'Could not load approved categories.')).finally(() => setLoadingCategories(false))
  }, [])
  useEffect(() => {
    if (!productId) return
    if (authToken.isDemo()) { setLoadingProduct(false); return }
    api.admin.product(productId).then((record: any) => {
      setProduct(record)
      const image = record.images?.find((item: any) => item.primaryImage) || record.images?.[0] || null
      setPrimaryImage(image)
      setGalleryImages((record.images || []).filter((item: any) => item.id !== image?.id).map((item: any) => ({ ...item })))
      const currentOptions: OptionDraft[] = (record.options || []).map((option: any, index: number) => ({ id: option.id, nameEn: option.nameEn || '', nameAr: option.nameAr || '', type: option.type || 'SELECT', allowedValuesJson: typeof option.allowedValuesJson === 'string' ? option.allowedValuesJson : JSON.stringify(option.allowedValues || []), priceDelta: String(option.priceDelta ?? 0), priceMultiplier: String(option.priceMultiplier ?? 1), required: Boolean(option.required), displayOrder: option.displayOrder ?? index }))
      setOptions(currentOptions); setOriginalOptionIds(currentOptions.flatMap(option => option.id ? [option.id] : []))
    }).catch(cause => setMessage(cause instanceof Error ? cause.message : 'Could not load product details.')).finally(() => setLoadingProduct(false))
  }, [productId])

  function setOption(index: number, key: keyof OptionDraft, value: string | boolean | number) {
    setOptions(current => current.map((option, i) => i === index ? { ...option, [key]: value } : option))
  }

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); setBusy(true); setMessage('')
    const form = new FormData(event.currentTarget)
    const mode = String(form.get('pricingMode'))
    const currency = String(form.get('currency') || '').trim().toUpperCase()
    const fixed = String(form.get('fixedPrice') || '')
    const min = String(form.get('estimatedMinPrice') || '')
    const max = String(form.get('estimatedMaxPrice') || '')
    if (mode === 'FIXED' && !fixed) { setMessage(msg('Enter an approved fixed price or choose Request a Quote.', 'أدخل سعرًا ثابتًا معتمدًا أو اختر طلب عرض سعر.')); setBusy(false); return }
    if (mode === 'ESTIMATED' && (!min || !max || Number(min) > Number(max))) { setMessage(msg('Enter a valid estimated range. Minimum cannot exceed maximum.', 'أدخل نطاقًا تقديريًا صحيحًا. يجب ألا يتجاوز الحد الأدنى الحد الأعلى.')); setBusy(false); return }
    if (mode !== 'REQUEST_A_QUOTE' && !/^[A-Z]{3}$/.test(currency)) { setMessage(msg('Enter the approved 3-letter currency code.', 'أدخل رمز العملة المعتمد المكوّن من ثلاثة أحرف.')); setBusy(false); return }
    let cleanOptions: any[]
    try { cleanOptions = options.map((option, index) => ({ ...option, allowedValuesJson: JSON.stringify(JSON.parse(option.allowedValuesJson || '[]')), priceDelta: Number(option.priceDelta || 0), priceMultiplier: Number(option.priceMultiplier || 1), displayOrder: index })).map(option => { if (!option.nameEn || !option.nameAr) throw new Error('Each option needs a name in both languages.'); if (!Array.isArray(JSON.parse(option.allowedValuesJson))) throw new Error('Allowed values must be a JSON array.'); return option }) }
    catch (cause) { setMessage(cause instanceof Error ? cause.message : 'Check the product option values.'); setBusy(false); return }
    const image = form.get('imageUrl') ? { imageUrl: String(form.get('imageUrl')), altTextEn: String(form.get('imageAltEn') || ''), altTextAr: String(form.get('imageAltAr') || ''), conceptualRender: form.get('conceptualRender') === 'on', primaryImage: true, displayOrder: primaryImage?.displayOrder ?? 0 } : null
    const images = [...(image ? [image] : []), ...galleryImages.map((item, index) => ({ imageUrl: item.imageUrl, altTextEn: item.altTextEn || '', altTextAr: item.altTextAr || '', conceptualRender: Boolean(item.conceptualRender), primaryImage: false, displayOrder: index + 1 }))]
    const payload = { titleEn: form.get('titleEn'), titleAr: form.get('titleAr'), slug: form.get('slug'), descriptionEn: form.get('descriptionEn'), descriptionAr: form.get('descriptionAr'), specificationsEn: form.get('specificationsEn'), specificationsAr: form.get('specificationsAr'), categoryId: authToken.isDemo() ? null : Number(form.get('categoryId')), availabilityStatus: form.get('availabilityStatus'), pricingMode: mode, fixedPrice: mode === 'FIXED' ? Number(fixed) : null, estimatedMinPrice: mode === 'ESTIMATED' ? Number(min) : null, estimatedMaxPrice: mode === 'ESTIMATED' ? Number(max) : null, currency: currency || null, estimatedLeadTimeDays: form.get('estimatedLeadTimeDays') ? Number(form.get('estimatedLeadTimeDays')) : null, published: form.get('published') === 'on', images, options: cleanOptions }
    if (authToken.isDemo()) { setMessage(msg('Preview only: this product has not been saved.', 'معاينة فقط: لم يتم حفظ المنتج.')); setBusy(false); return }
    try {
      if (!productId) await api.admin.saveProduct(payload)
      else {
        const { images: _images, options: _options, ...productFields } = payload
        await api.admin.saveProduct({ ...productFields, deleted: false }, productId)
        const retained = cleanOptions.map((option: any, index: number) => ({ ...option, displayOrder: index }))
        for (const option of retained) {
          const { id, ...fields } = option
          if (id) await api.admin.updateOption(id, fields)
          else await api.admin.option(productId, fields)
        }
        for (const id of originalOptionIds) if (!retained.some((option: any) => option.id === id)) await api.admin.deleteOption(id)
        if (image && primaryImage?.id) await api.admin.updateProductImage(primaryImage.id, image)
        else if (image) await api.admin.addProductImage(productId, image)
        else if (primaryImage?.id) await api.admin.deleteProductImage(primaryImage.id)
        for (const imageId of deletedImageIds) await api.admin.deleteProductImage(imageId)
        for (const [index, item] of galleryImages.entries()) {
          const fields = { imageUrl: item.imageUrl, altTextEn: item.altTextEn || '', altTextAr: item.altTextAr || '', conceptualRender: Boolean(item.conceptualRender), primaryImage: false, displayOrder: index + 1 }
          if (item.id) await api.admin.updateProductImage(item.id, fields)
          else await api.admin.addProductImage(productId, fields)
        }
      }
      setMessage(msg(productId ? 'Product updated.' : 'Product created.', productId ? 'تم تحديث المنتج.' : 'تم إنشاء المنتج.'))
    }
    catch (cause) { setMessage(cause instanceof Error ? cause.message : msg('Unable to create product.', 'تعذر إنشاء المنتج.')) }
    finally { setBusy(false) }
  }

  return <><div className="admin-title"><div><div className="eyebrow">{msg('PRODUCT CATALOGUE', 'كتالوج المنتجات')}</div><h1>{msg(productId ? 'Edit product' : 'New product', productId ? 'تعديل المنتج' : 'منتج جديد')}</h1><p>{msg('Add verified product details, options, and approved pricing.', 'أضف بيانات المنتج الموثقة وخياراته وأسعاره المعتمدة.')}</p></div><Link to="/admin/products" className="button button-outline">{msg('Back to products', 'العودة إلى المنتجات')}</Link></div>{authToken.isDemo() && <div className="demo-banner">{msg('Interface preview · API is not connected · this form will not save', 'معاينة الواجهة · الـ API غير متصل · لن يحفظ هذا النموذج')}</div>}{message && <div className={message.includes('Could not') || message.includes('Unable') || message.includes('Enter') || message.includes('valid') || message.includes('needs') || message.includes('Allowed') ? 'inline-error' : 'success-box'} role="status">{message}</div>}{loadingProduct && <div className="admin-skeleton"><i/><i/><i/></div>}
    {!loadingProduct && <form className="editor-form product-editor-form" onSubmit={save}>
      <label>{msg('Name (English)', 'الاسم (الإنجليزية)')}<input name="titleEn" defaultValue={product?.titleEn} required maxLength={200}/></label><label>{msg('اسم المنتج (العربية)', 'اسم المنتج (العربية)')}<input name="titleAr" defaultValue={product?.titleAr} required dir="rtl" maxLength={200}/></label>
      <label>URL slug<input name="slug" defaultValue={product?.slug} required pattern="[a-z0-9-]+" maxLength={180}/></label><label>{msg('Approved category', 'الفئة المعتمدة')}<select name="categoryId" required defaultValue={product?.categoryId ?? ''} disabled={loadingCategories}><option value="" disabled>{msg('Choose category', 'اختر الفئة')}</option>{categoryRows.map(category => <option key={category.id} value={category.id}>{category.nameEn} / {category.nameAr}</option>)}</select></label>
      <label className="form-wide">{msg('Description (English)', 'الوصف (الإنجليزية)')}<textarea name="descriptionEn" defaultValue={product?.descriptionEn} rows={4} maxLength={5000}/></label><label className="form-wide">{msg('الوصف (العربية)', 'الوصف (العربية)')}<textarea name="descriptionAr" defaultValue={product?.descriptionAr} rows={4} dir="rtl" maxLength={5000}/></label>
      <label className="form-wide">{msg('Specifications (English)', 'المواصفات (الإنجليزية)')}<textarea name="specificationsEn" defaultValue={product?.specificationsEn} rows={3} maxLength={5000}/></label><label className="form-wide">{msg('المواصفات (العربية)', 'المواصفات (العربية)')}<textarea name="specificationsAr" defaultValue={product?.specificationsAr} rows={3} dir="rtl" maxLength={5000}/></label>
      <label>{msg('Availability', 'التوفر')}<select name="availabilityStatus" defaultValue={product?.availabilityStatus || 'AVAILABLE_TO_ORDER'}><option value="AVAILABLE_TO_ORDER">{msg('Available to order', 'متاح للطلب')}</option><option value="CUSTOMIZABLE">{msg('Customizable', 'قابل للتخصيص')}</option><option value="MADE_TO_ORDER">{msg('Made to order', 'يصنع عند الطلب')}</option><option value="UNDER_DEVELOPMENT">{msg('Under development', 'قيد التطوير')}</option></select></label><label>{msg('Estimated lead time (days)', 'مدة التصنيع التقديرية (أيام)')}<input name="estimatedLeadTimeDays" defaultValue={product?.estimatedLeadTimeDays} type="number" min="1" step="1"/></label>
      <label>{msg('Pricing type', 'نوع التسعير')}<select name="pricingMode" defaultValue={product?.pricingMode || 'REQUEST_A_QUOTE'}><option value="REQUEST_A_QUOTE">{msg('Request a quote', 'طلب عرض سعر')}</option><option value="FIXED">{msg('Fixed price', 'سعر ثابت')}</option><option value="ESTIMATED">{msg('Estimated range', 'نطاق تقديري')}</option></select></label><label>{msg('Currency code', 'رمز العملة')}<input name="currency" defaultValue={product?.currency} maxLength={3} pattern="[A-Za-z]{3}" placeholder={msg('Approved 3-letter code', 'رمز معتمد من 3 أحرف')}/></label>
      <label>{msg('Fixed price', 'السعر الثابت')}<input name="fixedPrice" defaultValue={product?.fixedPrice} type="number" min="0" step="0.01"/></label><label>{msg('Estimated minimum', 'الحد الأدنى التقديري')}<input name="estimatedMinPrice" defaultValue={product?.estimatedMinPrice} type="number" min="0" step="0.01"/></label><label>{msg('Estimated maximum', 'الحد الأعلى التقديري')}<input name="estimatedMaxPrice" defaultValue={product?.estimatedMaxPrice} type="number" min="0" step="0.01"/></label>
      <section className="form-wide product-image-editor"><div><b>{msg('Product image gallery', 'معرض صور المنتج')}</b><small>{msg('Use verified image URLs. Mark concept imagery clearly. The first image is the primary image.', 'استخدم روابط صور موثقة وحدد الصور التصورية. الصورة الأولى هي الرئيسية.')}</small></div><label>{msg('Primary image URL', 'رابط الصورة الرئيسية')}<input type="url" name="imageUrl" defaultValue={primaryImage?.imageUrl} placeholder="https://…"/></label><label>{msg('Image alt text (English)', 'النص البديل للصورة (إنجليزي)')}<input name="imageAltEn" defaultValue={primaryImage?.altTextEn} maxLength={250}/></label><label>{msg('النص البديل للصورة (عربي)', 'النص البديل للصورة (عربي)')}<input name="imageAltAr" defaultValue={primaryImage?.altTextAr} dir="rtl" maxLength={250}/></label><label className="check-label"><input type="checkbox" name="conceptualRender" defaultChecked={Boolean(primaryImage?.conceptualRender)}/>{msg('Conceptual / illustrative image', 'صورة تصورية / توضيحية')}</label><div className="options-editor-head"><b>{msg('Additional images', 'صور إضافية')}</b><button type="button" className="button button-outline" onClick={() => setGalleryImages(current => [...current, { imageUrl: '', altTextEn: '', altTextAr: '', conceptualRender: false }])}><Plus size={15}/>{msg('Add image', 'إضافة صورة')}</button></div>{galleryImages.map((item, index) => <div className="option-draft" key={item.id || `new-${index}`}><button type="button" className="remove-option" aria-label={msg('Remove image', 'حذف الصورة')} onClick={() => { if (item.id) setDeletedImageIds(current => [...current, item.id]); setGalleryImages(current => current.filter((_, i) => i !== index)) }}><Trash2 size={15}/></button><label>{msg('Image URL', 'رابط الصورة')}<input type="url" required value={item.imageUrl || ''} onChange={event => setGalleryImages(current => current.map((row, i) => i === index ? { ...row, imageUrl: event.target.value } : row))}/></label><label>{msg('Alt text (English)', 'النص البديل (إنجليزي)')}<input value={item.altTextEn || ''} maxLength={250} onChange={event => setGalleryImages(current => current.map((row, i) => i === index ? { ...row, altTextEn: event.target.value } : row))}/></label><label>{msg('النص البديل (عربي)', 'النص البديل (عربي)')}<input dir="rtl" value={item.altTextAr || ''} maxLength={250} onChange={event => setGalleryImages(current => current.map((row, i) => i === index ? { ...row, altTextAr: event.target.value } : row))}/></label><label className="check-label"><input type="checkbox" checked={Boolean(item.conceptualRender)} onChange={event => setGalleryImages(current => current.map((row, i) => i === index ? { ...row, conceptualRender: event.target.checked } : row))}/>{msg('Conceptual / illustrative image', 'صورة تصورية / توضيحية')}</label></div>)}</section>
      <section className="form-wide product-options-editor"><div className="options-editor-head"><div><b>{msg('Product options', 'خيارات المنتج')}</b><small>{msg('Options appear on the product detail and order form.', 'تظهر الخيارات في صفحة المنتج ونموذج الطلب.')}</small></div><button type="button" className="button button-outline" onClick={() => setOptions(current => [...current, blankOption()])}><Plus size={15}/>{msg('Add option', 'إضافة خيار')}</button></div>{options.map((option, index) => <div className="option-draft" key={index}><button type="button" className="remove-option" aria-label={msg('Remove option', 'حذف الخيار')} onClick={() => setOptions(current => current.filter((_, i) => i !== index))}><Trash2 size={15}/></button><label>{msg('Option name (English)', 'اسم الخيار (إنجليزي)')}<input value={option.nameEn} onChange={event => setOption(index, 'nameEn', event.target.value)} required/></label><label>{msg('اسم الخيار (عربي)', 'اسم الخيار (عربي)')}<input value={option.nameAr} dir="rtl" onChange={event => setOption(index, 'nameAr', event.target.value)} required/></label><label>{msg('Input type', 'نوع الإدخال')}<select value={option.type} onChange={event => setOption(index, 'type', event.target.value)}>{['SELECT', 'TEXT', 'COLOR', 'NUMBER', 'DIMENSION'].map(type => <option key={type}>{type}</option>)}</select></label><label>{msg('Allowed values (JSON array)', 'القيم المتاحة (مصفوفة JSON)')}<input value={option.allowedValuesJson} onChange={event => setOption(index, 'allowedValuesJson', event.target.value)} placeholder='["Small", "Large"]'/></label><label>{msg('Price adjustment', 'تعديل السعر')}<input type="number" step="0.01" value={option.priceDelta} onChange={event => setOption(index, 'priceDelta', event.target.value)}/></label><label>{msg('Price multiplier', 'معامل السعر')}<input type="number" min="0" step="0.01" value={option.priceMultiplier} onChange={event => setOption(index, 'priceMultiplier', event.target.value)}/></label><label className="check-label"><input type="checkbox" checked={option.required} onChange={event => setOption(index, 'required', event.target.checked)}/>{msg('Required option', 'خيار مطلوب')}</label></div>)}</section>
      <label className="form-wide check-label"><input name="published" type="checkbox" defaultChecked={Boolean(product?.published)}/>{msg('Publish this product', 'نشر هذا المنتج')}</label><div className="form-wide"><button disabled={busy || loadingCategories} className="button button-blue">{busy ? msg('Saving…', 'جارٍ الحفظ…') : msg(productId ? 'Save changes' : 'Save product', productId ? 'حفظ التغييرات' : 'حفظ المنتج')}<ArrowRight size={16}/></button></div>
    </form>}
  </>
}
