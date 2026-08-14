import { useEffect, useState } from 'react'
import api from '../api/client'
import StatusBadge from '../components/StatusBadge'

const FILTERS = ['All', 'COMPLETED', 'FAILED', 'PENDING']

export default function Transactions() {
  const [transactions, setTransactions] = useState([])
  const [loading, setLoading] = useState(true)
  const [filter, setFilter] = useState('All')

  useEffect(() => {
    api.get('/api/transfers')
      .then(res => setTransactions(res.data))
      .finally(() => setLoading(false))
  }, [])

  const filtered = filter === 'All' ? transactions : transactions.filter(t => t.status === filter)
  const counts = {
    All: transactions.length,
    COMPLETED: transactions.filter(t => t.status === 'COMPLETED').length,
    FAILED: transactions.filter(t => t.status === 'FAILED').length,
    PENDING: transactions.filter(t => t.status === 'PENDING').length,
  }

  return (
    <div className="p-8 space-y-6">
      {/* Filter tabs */}
      <div className="flex gap-1 bg-white border border-slate-200 rounded-xl p-1 w-fit shadow-sm">
        {FILTERS.map(f => (
          <button
            key={f}
            onClick={() => setFilter(f)}
            className={`px-4 py-1.5 rounded-lg text-sm font-medium transition-all ${
              filter === f
                ? 'bg-indigo-600 text-white shadow-sm'
                : 'text-slate-500 hover:text-slate-800'
            }`}
          >
            {f} <span className={`ml-1 text-xs ${filter === f ? 'text-indigo-200' : 'text-slate-400'}`}>({counts[f]})</span>
          </button>
        ))}
      </div>

      {/* Table */}
      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
          <p className="text-sm font-semibold text-slate-800">Transfer History</p>
          <span className="text-xs text-slate-400">{filtered.length} record{filtered.length !== 1 ? 's' : ''}</span>
        </div>

        {loading ? (
          <div className="px-6 py-12 text-center text-slate-400 text-sm">Loading…</div>
        ) : filtered.length === 0 ? (
          <div className="px-6 py-12 text-center text-slate-400 text-sm">No transactions found.</div>
        ) : (
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-slate-50 text-left text-xs text-slate-500 uppercase tracking-wide">
                <th className="px-6 py-3 font-medium">ID</th>
                <th className="px-6 py-3 font-medium">From Account</th>
                <th className="px-6 py-3 font-medium">To Account</th>
                <th className="px-6 py-3 font-medium">Amount</th>
                <th className="px-6 py-3 font-medium">Status</th>
                <th className="px-6 py-3 font-medium">Date</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {[...filtered].reverse().map(t => (
                <tr key={t.id} className="hover:bg-slate-50 transition-colors">
                  <td className="px-6 py-3.5 text-slate-400 font-mono text-xs">#{t.id}</td>
                  <td className="px-6 py-3.5">
                    <span className="inline-flex items-center gap-1.5 text-slate-700">
                      <span className="w-6 h-6 rounded-full bg-slate-100 flex items-center justify-center text-xs font-semibold text-slate-500">
                        {t.fromAccountId}
                      </span>
                      Account #{t.fromAccountId}
                    </span>
                  </td>
                  <td className="px-6 py-3.5">
                    <span className="inline-flex items-center gap-1.5 text-slate-700">
                      <span className="w-6 h-6 rounded-full bg-slate-100 flex items-center justify-center text-xs font-semibold text-slate-500">
                        {t.toAccountId}
                      </span>
                      Account #{t.toAccountId}
                    </span>
                  </td>
                  <td className="px-6 py-3.5 font-bold text-slate-800">£{(t.amount ?? 0).toLocaleString('en-GB', { minimumFractionDigits: 2 })}</td>
                  <td className="px-6 py-3.5"><StatusBadge status={t.status} /></td>
                  <td className="px-6 py-3.5 text-slate-400 text-xs">
                    {t.createdAt ? new Date(t.createdAt).toLocaleString('en-GB') : '—'}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
