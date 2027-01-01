import { useEffect, useState, type FormEvent } from 'react'
import { LockKeyhole, Save, Settings2 } from 'lucide-react'
import { api, authToken } from './lib/api'
import { useArabic } from './lib/language'

export function AdminSettings() {
  const ar = useArabic(), msg = (en: string, arabic: string) => ar ? arabic : en
  const [rows, setRows] = useState<any[]>([])
  const [values, setValues] = useState<Record<string, string>>({})
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState<string | null>(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [newKey, setNewKey] = useState('')
  const [newValue, setNewValue] = useState('')
  const [newEditable, setNewEditable] = useState(true)
  async function load() {
    setLoading(true); setError('')
    if (authToken.isDemo()) { setRows([]); setValues({}); setLoading(false); return }
    try { const result = await api.admin.settings(); setRows(result); setValues(Object.fromEntries(result.map((item: any) => [item.settingKey, item.settingValue ?? '']))) }
    catch (cause) { setError(cause instanceof Error ? cause.message : 'Could not load settings.') }
    finally { setLoading(false) }
  }
  useEffect(() => { void load() }, [])
  async function save(row: any) {
    const key = row.settingKey
    if (authToken.isDemo()) { setNotice(msg('Preview only: settings were not saved.', 'معاينة فقط: لم يتم حفظ الإعدادات.')); return }
    setSaving(key); setError(''); setNotice('')
    try { await api.admin.saveSetting({ settingKey: key, settingValue: values[key] ?? '', editableByAdmin: row.editableByAdmin }); setNotice(msg(`Saved ${key}.`, `تم حفظ ${key}.`)); await load() }
    catch (cause) { setError(cause instanceof Error ? cause.message : `Could not save ${key}.`) }
    finally { setSaving(null) }
  }
  async function addSetting(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); const key = newKey.trim()
    if (!key) return
    if (authToken.isDemo()) { setNotice(msg('Preview only: setting was not saved.', 'معاينة فقط: لم يتم حفظ الإعداد.')); return }
    setSaving(key); setError(''); setNotice('')
    try { await api.admin.saveSetting({ settingKey: key, settingValue: newValue, editableByAdmin: newEditable }); setNewKey(''); setNewValue(''); setNotice(msg(`Created ${key}.`, `تم إنشاء ${key}.`)); await load() }
    catch (cause) { setError(cause instanceof Error ? cause.message : msg('Could not create setting.', 'تعذر إنشاء الإعداد.')) }
    finally { setSaving(null) }
  }
  return <><div className="admin-title"><div><div className="eyebrow">EDUCORE OPERATIONS</div><h1>{msg('System settings', 'إعدادات النظام')}</h1><p>{msg('Review governance and business values managed by Super Admins.', 'راجع قيم الحوكمة والأعمال التي يديرها المسؤول الأعلى.')}</p></div></div>{authToken.isDemo() && <div className="demo-banner">{msg('Interface preview · API is not connected · changes are not saved', 'معاينة الواجهة · الـ API غير متصل · التغييرات لا تُحفظ')}</div>}{error && <div className="inline-error" role="alert">{error}<button className="button button-outline" onClick={() => void load()}>{msg('Try again', 'أعد المحاولة')}</button></div>}{notice && <div className="admin-notice" role="status">{notice}</div>}
    {!loading && <form className="admin-panel setting-card" onSubmit={addSetting}><header><div><Settings2 size={16}/><b>{msg('Add setting', 'إضافة إعداد')}</b></div></header><label>{msg('Setting key', 'مفتاح الإعداد')}<input value={newKey} onChange={event => setNewKey(event.target.value)} maxLength={150} required/></label><label>{msg('Setting value', 'قيمة الإعداد')}<textarea rows={2} value={newValue} onChange={event => setNewValue(event.target.value)} maxLength={50000}/></label><label><input type="checkbox" checked={newEditable} onChange={event => setNewEditable(event.target.checked)}/>{msg('Editable by admins', 'قابل للتعديل من المسؤولين')}</label><button className="button button-blue" disabled={Boolean(saving)}><Save size={14}/>{msg('Create setting', 'إنشاء الإعداد')}</button></form>}
    {loading ? <div className="admin-skeleton"><i/><i/><i/></div> : rows.length ? <div className="settings-list">{rows.map(row => <section className="admin-panel setting-card" key={row.settingKey}><header><div><Settings2 size={16}/><b>{row.settingKey}</b></div>{row.editableByAdmin ? <span className="setting-editable">{msg('Editable', 'قابل للتعديل')}</span> : <span className="setting-locked"><LockKeyhole size={13}/>{msg('Governance locked', 'مقيد حوكميًا')}</span>}</header><p>{row.description || msg('System value controlled by EduCore governance.', 'قيمة نظام تخضع لحوكمة EduCore.')}</p><label>{msg('Setting value', 'قيمة الإعداد')}<textarea rows={2} disabled={!row.editableByAdmin || saving === row.settingKey} value={values[row.settingKey] ?? ''} onChange={event => setValues(current => ({ ...current, [row.settingKey]: event.target.value }))}/></label>{row.editableByAdmin && <button className="button button-outline" disabled={saving === row.settingKey || values[row.settingKey] === row.settingValue} onClick={() => void save(row)}><Save size={14}/>{saving === row.settingKey ? msg('Saving…','جارٍ الحفظ…') : msg('Save setting','حفظ الإعداد')}</button>}</section>)}</div> : <div className="admin-empty"><Settings2/><b>{msg('No settings are available', 'لا توجد إعدادات متاحة')}</b><span>{authToken.isDemo() ? msg('A connected Super Admin API is needed to show approved values.', 'يلزم اتصال API لمسؤول أعلى لعرض القيم المعتمدة.') : msg('No settings were returned by the API.', 'لم يُرجع الـ API أي إعدادات.')}</span></div>}</>
}
