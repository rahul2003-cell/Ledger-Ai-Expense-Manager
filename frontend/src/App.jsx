import React, { useEffect, useState, useCallback } from 'react'
import { motion } from 'framer-motion'
import { Wallet } from 'lucide-react'
import ExpenseForm from './components/ExpenseForm'
import ExpenseList from './components/ExpenseList'
import SpendDonut from './components/SpendDonut'
import ChatPanel from './components/ChatPanel'
import { expenseApi } from './api/client'

export default function App() {
  const [expenses, setExpenses] = useState([])
  const [summary, setSummary] = useState([])
  const [loading, setLoading] = useState(true)

  const load = useCallback(async () => {
    const [e, s] = await Promise.all([expenseApi.getAll(), expenseApi.summary()])
    setExpenses(e.data)
    setSummary(s.data)
  }, [])

  useEffect(() => {
    load().finally(() => setLoading(false))
  }, [load])

  const total = expenses.reduce((sum, e) => sum + Number(e.amount), 0)

  return (
    <div className="min-h-screen paper-texture bg-paper-100">
      <header className="border-b border-ink-900/8 bg-paper-50/80 backdrop-blur">
        <div className="mx-auto flex max-w-6xl items-center gap-3 px-6 py-5">
          <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-ledger-600">
            <Wallet size={17} className="text-white" />
          </div>
          <div>
            <p className="font-display text-lg font-bold text-ink-900">Ledger AI</p>
            <p className="-mt-0.5 text-[11px] uppercase tracking-widest text-ink-400">Expense &amp; invoice manager</p>
          </div>
          <div className="ml-auto text-right">
            <p className="font-mono text-xl font-bold text-ink-900">${total.toLocaleString(undefined, { maximumFractionDigits: 2 })}</p>
            <p className="text-[11px] text-ink-400">Total tracked</p>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-6 py-8">
        <div className="grid gap-6 lg:grid-cols-3">
          <motion.div
            initial={{ opacity: 0, y: 12 }}
            animate={{ opacity: 1, y: 0 }}
            className="space-y-6 lg:col-span-1"
          >
            <ExpenseForm onCreated={load} />
          </motion.div>

          <motion.div
            initial={{ opacity: 0, y: 12 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
            className="space-y-6 lg:col-span-2"
          >
            <div className="grid gap-6 md:grid-cols-2">
              <div className="rounded-xl2 border border-ink-900/8 bg-white p-6 shadow-paper">
                <p className="mb-4 font-display text-sm font-semibold text-ink-900">Spend by category</p>
                {summary.length === 0 ? (
                  <p className="py-10 text-center text-sm text-ink-400">No data yet — log an expense to see the breakdown.</p>
                ) : (
                  <SpendDonut data={summary} />
                )}
              </div>
              <ChatPanel />
            </div>

            {loading ? (
              <div className="rounded-xl2 border border-ink-900/8 bg-white p-10 text-center text-sm text-ink-400 shadow-paper">
                Loading…
              </div>
            ) : (
              <ExpenseList expenses={expenses} />
            )}
          </motion.div>
        </div>
      </main>

      <footer className="mx-auto max-w-6xl px-6 pb-10 text-center text-xs text-ink-400/70">
        Receipt scanning uses AI vision — no native OCR install required.
      </footer>
    </div>
  )
}
