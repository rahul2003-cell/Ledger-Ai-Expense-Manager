import React from 'react'
import { motion } from 'framer-motion'
import { Sparkles } from 'lucide-react'

const CATEGORY_COLOR = {
  Travel: 'bg-ledger-600/10 text-ledger-600',
  Meals: 'bg-gold-500/15 text-gold-500',
  Software: 'bg-ledger-400/15 text-ledger-500',
  Supplies: 'bg-ink-400/15 text-ink-500',
  Utilities: 'bg-rose-500/10 text-rose-500',
  Marketing: 'bg-gold-400/15 text-gold-500',
  Other: 'bg-ink-400/10 text-ink-400',
}

export default function ExpenseList({ expenses }) {
  return (
    <div className="rounded-xl2 border border-ink-900/8 bg-white shadow-paper">
      <div className="border-b border-ink-900/8 px-6 py-4">
        <p className="font-display text-sm font-semibold text-ink-900">Recent expenses</p>
      </div>
      <div className="max-h-[420px] overflow-y-auto">
        {expenses.length === 0 ? (
          <p className="px-6 py-8 text-center text-sm text-ink-400">No expenses logged yet.</p>
        ) : (
          <table className="w-full text-left text-sm">
            <tbody>
              {expenses.map((e, i) => (
                <motion.tr
                  key={e.id}
                  initial={{ opacity: 0, x: -8 }}
                  animate={{ opacity: 1, x: 0 }}
                  transition={{ delay: Math.min(i * 0.03, 0.4) }}
                  className="border-b border-ink-900/5 last:border-0 hover:bg-paper-100"
                >
                  <td className="px-6 py-3.5">
                    <p className="font-medium text-ink-900">{e.vendor}</p>
                    {e.description && <p className="mt-0.5 text-xs text-ink-400">{e.description}</p>}
                  </td>
                  <td className="px-3 py-3.5">
                    <span className={`inline-flex items-center gap-1 rounded-full px-2.5 py-1 text-[11px] font-medium ${CATEGORY_COLOR[e.category] || CATEGORY_COLOR.Other}`}>
                      {e.category}
                      {e.aiCategorized && <Sparkles size={9} />}
                    </span>
                  </td>
                  <td className="px-3 py-3.5 font-mono text-xs text-ink-400">{e.expenseDate}</td>
                  <td className="px-6 py-3.5 text-right font-mono font-semibold text-ink-900">
                    ${Number(e.amount).toFixed(2)}
                  </td>
                </motion.tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
