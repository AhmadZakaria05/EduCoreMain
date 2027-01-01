import { useCallback, useEffect, useState } from 'react'
import { Bell, Check, ExternalLink, RefreshCw } from 'lucide-react'
import { Link } from 'react-router-dom'
import { api, authToken } from './lib/api'
import { useArabic } from './lib/language'

export function AdminNotifications() {
  const ar = useArabic(), msg = (en: string, arabic: string) => ar ? arabic : en
  const [rows, setRows] = useState<any[]>([])
  const [unreadOnly, setUnreadOnly] = useState(false)
  const [loading, setLoading] = useState(true)
  const [busyId, setBusyId] = useState<number | null>(null)
  const [error, setError] = useState('')

  const load = useCallback(async () => {
    setLoading(true); setError('')
    if (authToken.isDemo()) { setRows([]); setLoading(false); return }
    try { setRows(await api.admin.notifications(unreadOnly)) }
    catch (cause) { setError(cause instanceof Error ? cause.message : msg('Could not load notifications.', 'تعذر تحميل الإشعارات.')) }
    finally { setLoading(false) }
  }, [unreadOnly, ar])

  useEffect(() => { void load() }, [load])

  async function mark(row: any) {
    setBusyId(row.id); setError('')
    try {
      const updated = await api.admin.markNotification(row.id, !row.read)
      setRows(current => unreadOnly && updated.read ? current.filter(item => item.id !== row.id) : current.map(item => item.id === row.id ? updated : item))
    } catch (cause) { setError(cause instanceof Error ? cause.message : msg('Could not update this notification.', 'تعذر تحديث الإشعار.')) }
    finally { setBusyId(null) }
  }

  return <>
    <div className="admin-title"><div><div className="eyebrow">{msg('WORKSPACE', 'مساحة العمل')}</div><h1>{msg('Notifications', 'الإشعارات')}</h1><p>{msg('Updates sent to your admin account.', 'التحديثات المرسلة إلى حسابك الإداري.')}</p></div><button className="button button-outline" onClick={() => void load()} disabled={loading}><RefreshCw size={15}/>{msg('Refresh', 'تحديث')}</button></div>
    {authToken.isDemo() && <div className="demo-banner">{msg('Preview mode · notifications are not connected.', 'وضع المعاينة · الإشعارات غير متصلة.')}</div>}
    <div className="admin-panel notification-panel"><label className="check-label"><input type="checkbox" checked={unreadOnly} onChange={event => setUnreadOnly(event.target.checked)}/>{msg('Unread only', 'غير المقروءة فقط')}</label>
      {error && <div className="inline-error" role="alert">{error}<button className="button button-outline" onClick={() => void load()}>{msg('Try again', 'أعد المحاولة')}</button></div>}
      {loading ? <div className="admin-skeleton"><i/><i/><i/></div> : rows.length ? <div className="notification-list">{rows.map(row => <article className={`notification-row ${row.read ? 'read' : 'unread'}`} key={row.id}><div className="notification-icon"><Bell size={17}/></div><div className="notification-copy"><div><b>{row.title || msg('Update', 'تحديث')}</b>{!row.read && <span className="notification-unread-dot" aria-label={msg('Unread', 'غير مقروء')}/>}</div><p>{row.message}</p><small>{row.createdAt ? new Date(row.createdAt).toLocaleString(ar ? 'ar-JO' : 'en-US') : ''}</small>{row.link && String(row.link).startsWith('/') && <Link to={row.link}>{msg('Open related page', 'فتح الصفحة المرتبطة')} <ExternalLink size={13}/></Link>}</div><button className="row-action" disabled={busyId === row.id} onClick={() => void mark(row)}>{busyId === row.id ? msg('Saving…', 'جارٍ الحفظ…') : row.read ? msg('Mark unread', 'تحديد كغير مقروء') : <><Check size={14}/>{msg('Mark read', 'تحديد كمقروء')}</>}</button></article>)}</div> : <div className="admin-empty"><Bell/><b>{msg('No notifications', 'لا توجد إشعارات')}</b><span>{msg(unreadOnly ? 'There are no unread notifications.' : 'New workspace notifications will appear here.', unreadOnly ? 'لا توجد إشعارات غير مقروءة.' : 'ستظهر إشعارات مساحة العمل الجديدة هنا.')}</span></div>}
    </div>
  </>
}
