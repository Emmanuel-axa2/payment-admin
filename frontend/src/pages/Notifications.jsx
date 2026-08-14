import { useEffect, useState } from 'react'
import { Bell, CheckCircle, XCircle, RefreshCw } from 'lucide-react'
import api from '../api/client'

const statusIcon = {
  COMPLETED: <CheckCircle size={14} className="text-emerald-500" />,
  FAILED: <XCircle size={14} className="text-red-500" />,
}

const statusStyle = {
  COMPLETED: 'border-l-emerald-400',
  FAILED: 'border-l-red-400',
}

export default function Notifications() {
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(true)

  const fetch = () => {
    setLoading(true)
    api.get('/api/notifications')
      .then(res => setNotifications([...res.data].reverse()))
      .finally(() => setLoading(false))
  }

  useEffect(() => { fetch() }, [])

  return (
    <div className="p-8 space-y-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <span className="text-xs bg-indigo-100 text-indigo-700 font-semibold px-2.5 py-1 rounded-full">
            {notifications.length} alert{notifications.length !== 1 ? 's' : ''}
          </span>
        </div>
        <button onClick={fetch}
          className="flex items-center gap-1.5 text-xs text-slate-500 hover:text-slate-700 border border-slate-200 rounded-lg px-3 py-1.5 hover:bg-slate-50 transition-colors">
          <RefreshCw size={12} /> Refresh
        </button>
      </div>

      {loading && (
        <div className="text-center py-16 text-slate-400 text-sm">Loading…</div>
      )}

      {!loading && notifications.length === 0 && (
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm py-16 text-center">
          <Bell size={32} className="text-slate-300 mx-auto mb-3" />
          <p className="text-slate-400 text-sm font-medium">No notifications yet</p>
          <p className="text-slate-300 text-xs mt-1">Notifications appear here after transfers are processed</p>
        </div>
      )}

      {!loading && notifications.length > 0 && (
        <div className="space-y-2">
          {notifications.map((n, i) => (
            <div key={n.id ?? i}
              className={`bg-white border border-slate-200 border-l-4 ${statusStyle[n.status] ?? 'border-l-slate-300'} rounded-xl px-5 py-4 shadow-sm flex items-start gap-4 hover:shadow-md transition-shadow`}>
              <div className="mt-0.5 shrink-0">
                {statusIcon[n.status] ?? <Bell size={14} className="text-slate-400" />}
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium text-slate-800">{n.message ?? '—'}</p>
                <p className="text-xs text-slate-400 mt-0.5">Transfer #{n.transferId}</p>
              </div>
              <div className="text-right shrink-0 space-y-1">
                <span className={`inline-block text-xs font-medium px-2 py-0.5 rounded-full ${
                  n.status === 'COMPLETED' ? 'bg-emerald-50 text-emerald-700' :
                  n.status === 'FAILED' ? 'bg-red-50 text-red-700' : 'bg-slate-100 text-slate-600'
                }`}>{n.status}</span>
                {n.sentAt && (
                  <p className="text-xs text-slate-400 block">
                    {new Date(n.sentAt).toLocaleString('en-GB')}
                  </p>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
