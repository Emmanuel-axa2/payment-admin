import { useLocation } from 'react-router-dom'
import { RefreshCw } from 'lucide-react'

const titles = {
  '/': { title: 'Dashboard', sub: 'Overview of all platform activity' },
  '/accounts': { title: 'Accounts', sub: 'Manage all customer accounts' },
  '/transfer': { title: 'New Transfer', sub: 'Initiate a funds transfer' },
  '/transactions': { title: 'Transactions', sub: 'Full transfer history' },
  '/notifications': { title: 'Notifications', sub: 'Payment event alerts' },
}

export default function TopBar({ onRefresh }) {
  const { pathname } = useLocation()
  const { title, sub } = titles[pathname] ?? { title: 'Admin', sub: '' }

  return (
    <div className="sticky top-0 z-10 bg-white border-b border-slate-200 px-8 py-4 flex items-center justify-between">
      <div>
        <h1 className="text-lg font-bold text-slate-800 leading-tight">{title}</h1>
        <p className="text-slate-400 text-xs mt-0.5">{sub}</p>
      </div>
      <div className="flex items-center gap-3">
        <span className="text-xs text-slate-400">{new Date().toLocaleDateString('en-GB', { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' })}</span>
        {onRefresh && (
          <button
            onClick={onRefresh}
            className="p-2 rounded-lg hover:bg-slate-100 text-slate-400 hover:text-slate-700 transition-colors"
            title="Refresh"
          >
            <RefreshCw size={14} />
          </button>
        )}
        <div className="w-px h-5 bg-slate-200" />
        <span className="text-xs font-medium bg-indigo-50 text-indigo-700 px-2.5 py-1 rounded-full">Admin</span>
      </div>
    </div>
  )
}
