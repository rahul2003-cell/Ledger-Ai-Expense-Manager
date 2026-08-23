import React, { useState } from 'react'
import { motion } from 'framer-motion'
import { Plus, Sparkles } from 'lucide-react'
import { expenseApi } from '../api/client'
import ReceiptUpload from './ReceiptUpload'

const CATEGORIES = ['Travel', 'Meals', 'Software', 'Supplies', 'Utilities', 'Marketing', 'Other']

export default function ExpenseForm({ onCreated }) {
  const [vendor, setVendor] = useState('')
  const [amount, setAmount] = useState('')
  const [category, setCategory] = useState('')
  const [description, setDescription] = useState('')
  const [expenseDate, setExpenseDate] = useState(new Date().toISOString().slice(0, 10))
  const [submitting, setSubmitting] = useState(false)

  const applyExtracted = (data) => {
    setVendor(data.vendor || '')
    setAmount(data.amount || '')
    setCategory(data.category || '')
    if (data.expenseDate) setExpenseDate(data.expenseDate)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!vendor.trim() || !amount) return
    setSubmitting(true)
    try {
      await expenseApi.create({
        vendor,
        amount: Number(amount),
        category: category || undefined,
        description,
        expenseDate,
      })
      setVendor(''); setAmount(''); setCategory(''); setDescription('')
      onCreated()
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="rounded-xl2 border border-ink-900/8 bg-white p-6 shadow-paper">
      <p className="mb-4 font-display text-sm font-semibold text-ink-900">Log an expense</p>

      <ReceiptUpload onExtracted={applyExtracted} />

      <form onSubmit={handleSubmit} className="mt-5 space-y-3">
        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className="mb-1 block text-[11px] font-medium uppercase tracking-wide text-ink-400">Vendor</label>
            <input
              value={vendor}
              onChange={(e) => setVendor(e.target.value)}
              placeholder="Starbucks"
              className="w-full rounded-lg border border-ink-900/10 bg-paper-100 px-3 py-2 text-sm outline-none focus:border-ledger-500"
            />
          </div>
          <div>
            <label className="mb-1 block text-[11px] font-medium uppercase tracking-wide text-ink-400">Amount ($)</label>
            <input
              type="number"
              step="0.01"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              placeholder="24.50"
              className="w-full rounded-lg border border-ink-900/10 bg-paper-100 px-3 py-2 text-sm font-mono outline-none focus:border-ledger-500"
            />
          </div>
        </div>

        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className="mb-1 flex items-center gap-1 text-[11px] font-medium uppercase tracking-wide text-ink-400">
              Category <span className="normal-case text-ink-400/70">(optional)</span>
            </label>
            <select
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              className="w-full rounded-lg border border-ink-900/10 bg-paper-100 px-3 py-2 text-sm outline-none focus:border-ledger-500"
            >
              <option value="">Let AI categorize</option>
              {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
            </select>
          </div>
          <div>
            <label className="mb-1 block text-[11px] font-medium uppercase tracking-wide text-ink-400">Date</label>
            <input
              type="date"
              value={expenseDate}
              onChange={(e) => setExpenseDate(e.target.value)}
              className="w-full rounded-lg border border-ink-900/10 bg-paper-100 px-3 py-2 text-sm outline-none focus:border-ledger-500"
            />
          </div>
        </div>

        <div>
          <label className="mb-1 block text-[11px] font-medium uppercase tracking-wide text-ink-400">Note (optional)</label>
          <input
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="What was this for?"
            className="w-full rounded-lg border border-ink-900/10 bg-paper-100 px-3 py-2 text-sm outline-none focus:border-ledger-500"
          />
        </div>

        <motion.button
          whileHover={{ scale: 1.01 }}
          whileTap={{ scale: 0.99 }}
          type="submit"
          disabled={submitting || !vendor.trim() || !amount}
          className="flex w-full items-center justify-center gap-2 rounded-lg bg-ledger-600 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-ledger-500 disabled:opacity-40"
        >
          {submitting ? <Sparkles size={14} className="animate-pulse" /> : <Plus size={14} />}
          {submitting ? 'Saving…' : 'Add expense'}
        </motion.button>
      </form>
    </div>
  )
}
