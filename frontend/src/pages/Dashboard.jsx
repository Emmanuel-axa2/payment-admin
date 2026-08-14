import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Wallet, ArrowLeftRight, CheckCircle, XCircle, TrendingUp, ArrowRight } from 'lucide-react'
import api from '../api/client'
import StatusBadge from '../components/StatusBadge'

function StatCard({ icon: Icon, label, value, sub, color }) {
  return (
    <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
      <div className="flex items-start justify-between">
        <div>
          <p className="text-xs font-medium text-slate-500 uppercase tracking-wide">{label}</p>
          <p className="text-2xl font-bold text-slate-800 mt-1">{value}</p>
          {sub && <p className="text-xs text-slate-400 mt-1">{sub}</p>}
        </div>
        <div className={`w-10 h-10 rounded-xl flex items-center justify-center ${color}`}>
          <Icon size={18} className="text-white" />
        </div>
      </div>
    </div>
  )
}

export default function Dashboard() {
  const [accounts, setAccounts] = useState([])
  const [transfers, setTransfers] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      api.get('/api/accounts'),
      api.get('/api/transfers'),
    ]).then(([a, t]) => {
      setAccounts(a.data)
      setTransfers(t.data)
    }).finally(() => setLoading(false))
  }, [])

  const totalBalance = accounts.reduce((s, a) => s + (a.accountBalance ?? 0), 0)
  const completed = transfers.filter(t => t.status === 'COMPLETED').length
  const failed = transfers.filter(t => t.status === 'FAILED').length
  const recent = [...transfers].reverse().slice(0, 6)

  if (loading) {
    return (
      <div className="p-8 flex items-center justify-center min-h-64">
        <div className="text-slate-400 text-sm">Loading dashboard…</div>
      </div>
    )
  }

  return (
    <div className="p-8 space-y-8">
      {/* Stat cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          icon={Wallet}
          label="Total Accounts"
          value={accounts.length}
          sub="Active accounts"
          color="bg-indigo-500"
        />
        <StatCard
          icon={TrendingUp}
          label="Total Balance"
          value={`£${totalBalance.toLocaleString('en-GB', { minimumFractionDigits: 2 })}`}
          sub="Across all accounts"
          color="bg-violet-500"
        />
        <StatCard
          icon={CheckCircle}
          label="Completed"
          value={completed}
          sub={`${transfers.length} total transfers`}
          color="bg-emerald-500"
        />
        <StatCard
          icon={XCircle}
          label="Failed"
          value={failed}
          sub={failed > 0 ? `${Math.round((failed / transfers.length) * 100)}% failure rate` : 'No failures'}
          color="bg-red-500"
        />
      </div>

      {/* Recent transfers */}
      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
          <div>
            <h2 className="text-sm font-semibold text-slate-800">Recent Transfers</h2>
            <p className="text-xs text-slate-400 mt-0.5">Latest 6 transactions</p>
          </div>
          <Link to="/transactions" className="flex items-center gap-1 text-xs text-indigo-600 hover:text-indigo-700 font-medium">
            View all <ArrowRight size={12} />
          </Link>
        </div>
        {recent.length === 0 ? (
          <div className="px-6 py-12 text-center text-slate-400 text-sm">No transfers yet.</div>
        ) : (
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-slate-50 text-left text-xs text-slate-500 uppercase tracking-wide">
                <th className="px-6 py-3 font-medium">ID</th>
                <th className="px-6 py-3 font-medium">From → To</th>
                <th className="px-6 py-3 font-medium">Amount</th>
                <th className="px-6 py-3 font-medium">Status</th>
                <th className="px-6 py-3 font-medium">Date</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {recent.map(t => (
                <tr key={t.id} className="hover:bg-slate-50 transition-colors">
                  <td className="px-6 py-3.5 text-slate-400 font-mono text-xs">#{t.id}</td>
                  <td className="px-6 py-3.5 text-slate-700">
                    <span className="font-medium">#{t.fromAccountId}</span>
                    <span className="text-slate-400 mx-1.5">→</span>
                    <span className="font-medium">#{t.toAccountId}</span>
                  </td>
                  <td className="px-6 py-3.5 font-semibold text-slate-800">£{(t.amount ?? 0).toLocaleString('en-GB', { minimumFractionDigits: 2 })}</td>
                  <td className="px-6 py-3.5"><StatusBadge status={t.status} /></td>
                  <td className="px-6 py-3.5 text-slate-400 text-xs">{t.createdAt ? new Date(t.createdAt).toLocaleString('en-GB') : '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {/* Account balances */}
      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
          <div>
            <h2 className="text-sm font-semibold text-slate-800">Account Overview</h2>
            <p className="text-xs text-slate-400 mt-0.5">All customer accounts</p>
          </div>
          <Link to="/accounts" className="flex items-center gap-1 text-xs text-indigo-600 hover:text-indigo-700 font-medium">
            Manage <ArrowRight size={12} />
          </Link>
        </div>
        <div className="divide-y divide-slate-100">
          {accounts.map(a => (
            <div key={a.id} className="px-6 py-3.5 flex items-center justify-between hover:bg-slate-50 transition-colors">
              <div className="flex items-center gap-3">
                <div className="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center">
                  <span className="text-indigo-600 text-xs font-bold">{(a.accountHolderName ?? '?')[0]}</span>
                </div>
                <div>
                  <p className="text-sm font-medium text-slate-800">{a.accountHolderName}</p>
                  <p className="text-xs text-slate-400">{a.accountType} · #{a.id}</p>
                </div>
              </div>
              <span className="text-sm font-bold text-slate-800">
                £{(a.accountBalance ?? 0).toLocaleString('en-GB', { minimumFractionDigits: 2 })}
              </span>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
