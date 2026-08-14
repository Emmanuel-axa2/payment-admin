import { useEffect, useState } from 'react'
import { ArrowRight, CheckCircle, AlertCircle } from 'lucide-react'
import api from '../api/client'

export default function Transfer() {
  const [accounts, setAccounts] = useState([])
  const [form, setForm] = useState({ fromAccountId: '', toAccountId: '', amount: '' })
  const [submitting, setSubmitting] = useState(false)
  const [result, setResult] = useState(null)

  useEffect(() => {
    api.get('/api/accounts').then(res => setAccounts(res.data)).catch(() => {})
  }, [])

  const fromAccount = accounts.find(a => String(a.id) === String(form.fromAccountId))
  const toAccount = accounts.find(a => String(a.id) === String(form.toAccountId))

  const handleSubmit = async e => {
    e.preventDefault()
    setResult(null)
    setSubmitting(true)
    try {
      const res = await api.post('/api/transfers', {
        fromAccountId: parseInt(form.fromAccountId),
        toAccountId: parseInt(form.toAccountId),
        amount: parseFloat(form.amount),
      })
      setResult({ type: 'success', transferId: res.data?.id })
      setForm({ fromAccountId: '', toAccountId: '', amount: '' })
    } catch (err) {
      const msg = err.response?.data?.message ?? err.response?.data ?? 'Transfer failed.'
      setResult({ type: 'error', message: String(msg) })
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="p-8">
      <div className="max-w-xl space-y-6">
        {/* Form card */}
        <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-100">
            <p className="text-sm font-semibold text-slate-800">Transfer Details</p>
            <p className="text-xs text-slate-400 mt-0.5">Select accounts and enter an amount</p>
          </div>

          <form onSubmit={handleSubmit} className="p-6 space-y-5">
            {/* From */}
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1.5">From Account</label>
              <select required
                className="w-full border border-slate-300 rounded-lg px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 bg-white"
                value={form.fromAccountId}
                onChange={e => setForm(f => ({ ...f, fromAccountId: e.target.value }))}>
                <option value="">Select source account…</option>
                {accounts.map(a => (
                  <option key={a.id} value={a.id}>
                    #{a.id} — {a.accountHolderName} (£{(a.accountBalance ?? 0).toLocaleString('en-GB', { minimumFractionDigits: 2 })})
                  </option>
                ))}
              </select>
              {fromAccount && (
                <p className="text-xs text-slate-400 mt-1">
                  Available balance: <span className="font-semibold text-slate-600">£{(fromAccount.accountBalance ?? 0).toLocaleString('en-GB', { minimumFractionDigits: 2 })}</span>
                </p>
              )}
            </div>

            {/* Arrow indicator */}
            <div className="flex items-center justify-center">
              <div className="flex items-center gap-3 text-slate-300">
                <div className="flex-1 h-px bg-slate-200" />
                <div className="w-8 h-8 rounded-full bg-indigo-50 border border-indigo-100 flex items-center justify-center">
                  <ArrowRight size={14} className="text-indigo-500" />
                </div>
                <div className="flex-1 h-px bg-slate-200" />
              </div>
            </div>

            {/* To */}
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1.5">To Account</label>
              <select required
                className="w-full border border-slate-300 rounded-lg px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 bg-white"
                value={form.toAccountId}
                onChange={e => setForm(f => ({ ...f, toAccountId: e.target.value }))}>
                <option value="">Select destination account…</option>
                {accounts.filter(a => String(a.id) !== String(form.fromAccountId)).map(a => (
                  <option key={a.id} value={a.id}>
                    #{a.id} — {a.accountHolderName} ({a.accountType})
                  </option>
                ))}
              </select>
              {toAccount && (
                <p className="text-xs text-slate-400 mt-1">Recipient: <span className="font-semibold text-slate-600">{toAccount.accountHolderName}</span></p>
              )}
            </div>

            {/* Amount */}
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1.5">Amount</label>
              <div className="relative">
                <span className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 text-sm font-medium">£</span>
                <input
                  type="number" min="0.01" step="0.01" required placeholder="0.00"
                  className="w-full border border-slate-300 rounded-lg pl-7 pr-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  value={form.amount}
                  onChange={e => setForm(f => ({ ...f, amount: e.target.value }))}
                />
              </div>
            </div>

            {/* Summary */}
            {fromAccount && toAccount && form.amount && (
              <div className="bg-indigo-50 border border-indigo-100 rounded-lg px-4 py-3 text-xs text-indigo-700 space-y-1">
                <p><span className="font-semibold">{fromAccount.accountHolderName}</span> → <span className="font-semibold">{toAccount.accountHolderName}</span></p>
                <p>Amount: <span className="font-bold text-indigo-800">£{parseFloat(form.amount || 0).toLocaleString('en-GB', { minimumFractionDigits: 2 })}</span></p>
              </div>
            )}

            <button type="submit" disabled={submitting}
              className="w-full bg-indigo-600 text-white text-sm font-semibold py-2.5 rounded-lg hover:bg-indigo-700 disabled:opacity-60 transition-colors flex items-center justify-center gap-2">
              {submitting ? 'Processing…' : <><ArrowRight size={14} /> Send Transfer</>}
            </button>
          </form>
        </div>

        {/* Result */}
        {result && (
          <div className={`flex items-start gap-3 px-5 py-4 rounded-xl border text-sm ${
            result.type === 'success'
              ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
              : 'bg-red-50 border-red-200 text-red-700'
          }`}>
            {result.type === 'success'
              ? <CheckCircle size={16} className="shrink-0 mt-0.5 text-emerald-600" />
              : <AlertCircle size={16} className="shrink-0 mt-0.5 text-red-500" />}
            <div>
              {result.type === 'success'
                ? <><p className="font-semibold">Transfer successful</p><p className="text-xs mt-0.5 text-emerald-600">Transaction ID: #{result.transferId}</p></>
                : <><p className="font-semibold">Transfer failed</p><p className="text-xs mt-0.5">{result.message}</p></>}
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
