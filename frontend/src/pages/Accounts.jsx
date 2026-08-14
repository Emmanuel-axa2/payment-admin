import { useEffect, useState } from 'react'
import { Search, Plus, X } from 'lucide-react'
import api from '../api/client'

export default function Accounts() {
  const [accounts, setAccounts] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [form, setForm] = useState({ userId: '', accountHolderName: '', accountBalance: '', accountType: '' })
  const [creating, setCreating] = useState(false)
  const [formMsg, setFormMsg] = useState(null)

  const fetchAccounts = () => {
    setLoading(true)
    api.get('/api/accounts')
      .then(res => setAccounts(res.data))
      .finally(() => setLoading(false))
  }

  useEffect(() => { fetchAccounts() }, [])

  const handleSubmit = async e => {
    e.preventDefault()
    setFormMsg(null)
    setCreating(true)
    try {
      await api.post('/api/accounts', {
        userId: parseInt(form.userId),
        accountHolderName: form.accountHolderName,
        accountBalance: parseFloat(form.accountBalance) || 0,
        accountType: form.accountType,
      })
      setFormMsg({ type: 'ok', text: 'Account created successfully.' })
      setForm({ userId: '', accountHolderName: '', accountBalance: '', accountType: '' })
      fetchAccounts()
    } catch {
      setFormMsg({ type: 'err', text: 'Failed to create account.' })
    } finally {
      setCreating(false)
    }
  }

  const filtered = accounts.filter(a =>
    (a.accountHolderName ?? '').toLowerCase().includes(search.toLowerCase()) ||
    String(a.id).includes(search) ||
    String(a.userId).includes(search)
  )

  return (
    <div className="p-8 space-y-6">
      {/* Toolbar */}
      <div className="flex items-center gap-3">
        <div className="relative flex-1 max-w-sm">
          <Search size={14} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            placeholder="Search by name or ID…"
            value={search}
            onChange={e => setSearch(e.target.value)}
            className="w-full pl-9 pr-4 py-2 text-sm border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 bg-white"
          />
        </div>
        <button
          onClick={() => { setShowForm(f => !f); setFormMsg(null) }}
          className="flex items-center gap-2 bg-indigo-600 text-white text-sm font-medium px-4 py-2 rounded-lg hover:bg-indigo-700 transition-colors"
        >
          {showForm ? <X size={14} /> : <Plus size={14} />}
          {showForm ? 'Cancel' : 'New Account'}
        </button>
      </div>

      {/* Create form */}
      {showForm && (
        <div className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
          <h2 className="text-sm font-semibold text-slate-800 mb-4">Create Account</h2>
          <form onSubmit={handleSubmit} className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">User ID</label>
              <input type="number" required placeholder="e.g. 1"
                className="w-full border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                value={form.userId} onChange={e => setForm(f => ({ ...f, userId: e.target.value }))} />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Account Holder Name</label>
              <input type="text" required placeholder="Full name"
                className="w-full border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                value={form.accountHolderName} onChange={e => setForm(f => ({ ...f, accountHolderName: e.target.value }))} />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Initial Balance (£)</label>
              <input type="number" min="0" step="0.01" placeholder="0.00"
                className="w-full border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                value={form.accountBalance} onChange={e => setForm(f => ({ ...f, accountBalance: e.target.value }))} />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Account Type</label>
              <select required
                className="w-full border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 bg-white"
                value={form.accountType} onChange={e => setForm(f => ({ ...f, accountType: e.target.value }))}>
                <option value="">Select type</option>
                <option>Savings</option>
                <option>Current</option>
                <option>Credit</option>
              </select>
            </div>
            <div className="col-span-2 flex items-center gap-3">
              <button type="submit" disabled={creating}
                className="bg-indigo-600 text-white text-sm font-medium px-5 py-2 rounded-lg hover:bg-indigo-700 disabled:opacity-60 transition-colors">
                {creating ? 'Creating…' : 'Create Account'}
              </button>
              {formMsg && (
                <span className={`text-sm ${formMsg.type === 'ok' ? 'text-emerald-600' : 'text-red-600'}`}>
                  {formMsg.text}
                </span>
              )}
            </div>
          </form>
        </div>
      )}

      {/* Table */}
      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
          <p className="text-sm font-semibold text-slate-800">All Accounts</p>
          <span className="text-xs text-slate-400">{filtered.length} result{filtered.length !== 1 ? 's' : ''}</span>
        </div>

        {loading ? (
          <div className="px-6 py-12 text-center text-slate-400 text-sm">Loading…</div>
        ) : filtered.length === 0 ? (
          <div className="px-6 py-12 text-center text-slate-400 text-sm">No accounts found.</div>
        ) : (
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-slate-50 text-left text-xs text-slate-500 uppercase tracking-wide">
                <th className="px-6 py-3 font-medium">ID</th>
                <th className="px-6 py-3 font-medium">Holder</th>
                <th className="px-6 py-3 font-medium">Type</th>
                <th className="px-6 py-3 font-medium">User ID</th>
                <th className="px-6 py-3 font-medium text-right">Balance</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {filtered.map(a => (
                <tr key={a.id} className="hover:bg-slate-50 transition-colors">
                  <td className="px-6 py-3.5 text-slate-400 font-mono text-xs">#{a.id}</td>
                  <td className="px-6 py-3.5">
                    <div className="flex items-center gap-2.5">
                      <div className="w-7 h-7 rounded-full bg-indigo-100 flex items-center justify-center shrink-0">
                        <span className="text-indigo-600 text-xs font-bold">{(a.accountHolderName ?? '?')[0]}</span>
                      </div>
                      <span className="font-medium text-slate-800">{a.accountHolderName ?? '—'}</span>
                    </div>
                  </td>
                  <td className="px-6 py-3.5">
                    <span className="text-xs bg-slate-100 text-slate-600 px-2 py-0.5 rounded-full font-medium">{a.accountType ?? '—'}</span>
                  </td>
                  <td className="px-6 py-3.5 text-slate-500 text-xs">#{a.userId}</td>
                  <td className="px-6 py-3.5 font-bold text-slate-800 text-right">
                    £{(a.accountBalance ?? 0).toLocaleString('en-GB', { minimumFractionDigits: 2 })}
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
