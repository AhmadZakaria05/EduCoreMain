import { useState, type FormEvent } from 'react'
import { KeyRound, Save } from 'lucide-react'
import { api, authToken } from './lib/api'
import { useArabic } from './lib/language'

export function AdminProfile() {
  const ar = useArabic(), msg = (en: string, arabic: string) => ar ? arabic : en
  const [busy, setBusy] = useState(false), [error, setError] = useState(''), [notice, setNotice] = useState('')
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); setBusy(true); setError(''); setNotice('')
    const form = event.currentTarget, data = new FormData(form), current = String(data.get('currentPassword') || ''), next = String(data.get('newPassword') || ''), confirm = String(data.get('confirmPassword') || '')
    if (next !== confirm) { setError(msg('New passwords do not match.', 'كلمتا المرور الجديدتان غير متطابقتين.')); setBusy(false); return }
    if (next.length < 10) { setError(msg('Use at least 10 characters for the new password.', 'استخدم 10 أحرف على الأقل لكلمة المرور الجديدة.')); setBusy(false); return }
    if (authToken.isDemo()) { setNotice(msg('Preview only: password was not changed.', 'معاينة فقط: لم تتغير كلمة المرور.')); setBusy(false); return }
    try { await api.admin.changeMyPassword(current, next); form.reset(); setNotice(msg('Password updated.', 'تم تحديث كلمة المرور.')) }
    catch (cause) { setError(cause instanceof Error ? cause.message : msg('Unable to change password.', 'تعذر تغيير كلمة المرور.')) }
    finally { setBusy(false) }
  }
  return <><div className="admin-title"><div><div className="eyebrow">EDUCORE WORKSPACE</div><h1>{msg('Profile & security', 'الملف الشخصي والأمان')}</h1><p>{msg('Manage account security for your current session.', 'أدر أمان الحساب المستخدم في جلستك الحالية.')}</p></div></div>{authToken.isDemo() && <div className="demo-banner">{msg('Interface preview · account changes are not saved', 'معاينة الواجهة · لا تُحفظ تغييرات الحساب')}</div>}{error && <div className="inline-error" role="alert">{error}</div>}{notice && <div className="admin-notice" role="status">{notice}</div>}
    <form className="profile-password-card admin-panel" onSubmit={submit}><div><KeyRound size={18}/><h2>{msg('Change password', 'تغيير كلمة المرور')}</h2></div><label>{msg('Current password', 'كلمة المرور الحالية')}<input type="password" name="currentPassword" autoComplete="current-password" required/></label><label>{msg('New password', 'كلمة المرور الجديدة')}<input type="password" name="newPassword" autoComplete="new-password" minLength={10} required/></label><label>{msg('Confirm new password', 'تأكيد كلمة المرور الجديدة')}<input type="password" name="confirmPassword" autoComplete="new-password" minLength={10} required/></label><small>{msg('Password changes are handled by the API. A successful change will not reveal the current password.', 'يتولى الـ API تغيير كلمة المرور. لن يُكشف عن كلمة المرور الحالية عند نجاح العملية.')}</small><button className="button button-blue" disabled={busy}><Save size={15}/>{busy ? msg('Saving…', 'جارٍ الحفظ…') : msg('Update password', 'تحديث كلمة المرور')}</button></form>
  </>
}
