import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowRight, Eye, Save } from 'lucide-react'
import { api, authToken } from './lib/api'

type CmsValue = { title: string; content: string; published: boolean }
const blank: CmsValue = { title: '', content: '', published: false }

export function AdminCmsEditor({ pageKey }: { pageKey: string }) {
  const navigate = useNavigate()
  const [values, setValues] = useState<{ en: CmsValue; ar: CmsValue }>({ en: blank, ar: blank })
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const previewPath = ({ home: '/', impact: '/social-impact' } as Record<string, string>)[pageKey] || `/${pageKey}`
  useEffect(() => {
    let active = true
    if (authToken.isDemo()) { setLoading(false); return () => { active = false } }
    Promise.all((['en', 'ar'] as const).map(locale => api.admin.cmsPage(pageKey, locale).catch(cause => {
      if ((cause as { status?: number })?.status === 404) return null
      throw cause
    }))).then(([en, ar]) => {
      if (!active) return
      const read = (record: any): CmsValue => record ? { title: record.title || '', content: typeof record.content === 'string' ? record.content : JSON.stringify(record.content ?? '', null, 2), published: Boolean(record.published) } : blank
      setValues({ en: read(en), ar: read(ar) })
    }).catch(cause => { if (active) setError(cause instanceof Error ? cause.message : 'Could not load CMS content.') }).finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [pageKey])

  function change(locale: 'en' | 'ar', key: keyof CmsValue, value: string | boolean) {
    setValues(current => ({ ...current, [locale]: { ...current[locale], [key]: value } }))
  }

  async function save() {
    if (authToken.isDemo()) { setNotice('Preview only: content was not saved.'); return }
    setBusy(true); setError(''); setNotice('')
    const saved: string[] = []
    try {
      for (const locale of ['en', 'ar'] as const) { await api.admin.saveCmsPage({ pageKey, locale, ...values[locale] }); saved.push(locale) }
      setNotice('Both language versions were saved.')
      navigate('/admin/cms')
    } catch (cause) { setError(`${cause instanceof Error ? cause.message : 'Could not save CMS content.'}${saved.length ? ` Saved ${saved.join(', ')} only; review the other language and retry.` : ''}`) }
    finally { setBusy(false) }
  }

  return <><div className="admin-title"><div><div className="eyebrow">CONTENT MANAGEMENT</div><h1>Edit {pageKey} page</h1><p>Update English and Arabic page content independently.</p></div><div className="admin-title-actions"><Link to={previewPath} target="_blank" className="button button-outline"><Eye size={15}/>Preview page</Link><Link to="/admin/cms" className="button button-outline">Back to CMS</Link></div></div>
    {authToken.isDemo() && <div className="demo-banner">Interface preview · changes are not saved</div>}{error && <div className="inline-error" role="alert">{error}</div>}{notice && <div className="success-box" role="status">{notice}</div>}
    {loading ? <div className="admin-skeleton"><i/><i/><i/></div> : <div className="cms-editor-grid">{(['en', 'ar'] as const).map(locale => <section className="admin-panel cms-editor-card" key={locale} dir={locale === 'ar' ? 'rtl' : 'ltr'}><div className="panel-head"><h2>{locale === 'en' ? 'English' : 'العربية'}</h2><span>{locale.toUpperCase()}</span></div><label>{locale === 'en' ? 'Page title' : 'عنوان الصفحة'}<input value={values[locale].title} onChange={event => change(locale, 'title', event.target.value)} maxLength={240}/></label><label>{locale === 'en' ? 'Page content' : 'محتوى الصفحة'}<textarea rows={14} value={values[locale].content} onChange={event => change(locale, 'content', event.target.value)} maxLength={30000}/></label><label className="check-label"><input type="checkbox" checked={values[locale].published} onChange={event => change(locale, 'published', event.target.checked)}/>{locale === 'en' ? 'Published' : 'منشور'}</label></section>)}</div>}
    <div className="cms-save-row"><p>Publishing state and content are managed separately for each language.</p><button className="button button-blue" disabled={loading || busy} onClick={() => void save()}><Save size={15}/>{busy ? 'Saving…' : 'Save both versions'}<ArrowRight size={15}/></button></div>
  </>
}
