import React, { useState } from 'react'
import { motion } from 'framer-motion'
import { PieChart, Pie, Cell, ResponsiveContainer } from 'recharts'

const PALETTE = ['#0F5132', '#C9A24B', '#2FA36C', '#C6564A', '#5C6E64', '#DBB968', '#8A988F']

export default function SpendDonut({ data }) {
  const [activeIndex, setActiveIndex] = useState(null)
  const total = data.reduce((sum, d) => sum + Number(d.total), 0)
  const active = activeIndex !== null ? data[activeIndex] : null

  return (
    <div className="relative flex flex-col items-center">
      <div className="relative h-64 w-64">
        <ResponsiveContainer width="100%" height="100%">
          <PieChart>
            <Pie
              data={data}
              dataKey="total"
              nameKey="category"
              innerRadius={78}
              outerRadius={110}
              paddingAngle={2}
              startAngle={90}
              endAngle={-270}
              animationDuration={1100}
              animationEasing="ease-out"
              onMouseEnter={(_, i) => setActiveIndex(i)}
              onMouseLeave={() => setActiveIndex(null)}
            >
              {data.map((entry, i) => (
                <Cell
                  key={entry.category}
                  fill={PALETTE[i % PALETTE.length]}
                  stroke="#FAF7F0"
                  strokeWidth={3}
                  style={{
                    filter: activeIndex === i ? 'brightness(1.1)' : 'none',
                    transition: 'filter 0.2s',
                    cursor: 'pointer',
                  }}
                />
              ))}
            </Pie>
          </PieChart>
        </ResponsiveContainer>

        <motion.div
          key={active ? active.category : 'total'}
          initial={{ opacity: 0, scale: 0.9 }}
          animate={{ opacity: 1, scale: 1 }}
          transition={{ duration: 0.25 }}
          className="pointer-events-none absolute inset-0 flex flex-col items-center justify-center"
        >
          <span className="font-mono text-2xl font-bold text-ink-900">
            ${(active ? Number(active.total) : total).toLocaleString(undefined, { maximumFractionDigits: 0 })}
          </span>
          <span className="mt-1 text-xs font-medium uppercase tracking-wide text-ink-400">
            {active ? active.category : 'Total spend'}
          </span>
        </motion.div>
      </div>

      <div className="mt-6 grid w-full grid-cols-2 gap-x-4 gap-y-2">
        {data.map((entry, i) => (
          <button
            key={entry.category}
            onMouseEnter={() => setActiveIndex(i)}
            onMouseLeave={() => setActiveIndex(null)}
            className="flex items-center gap-2 rounded-lg px-2 py-1 text-left transition-colors hover:bg-paper-200"
          >
            <span
              className="h-2.5 w-2.5 flex-shrink-0 rounded-full"
              style={{ backgroundColor: PALETTE[i % PALETTE.length] }}
            />
            <span className="truncate text-xs font-medium text-ink-700">{entry.category}</span>
            <span className="ml-auto font-mono text-xs text-ink-400">
              ${Number(entry.total).toLocaleString(undefined, { maximumFractionDigits: 0 })}
            </span>
          </button>
        ))}
      </div>
    </div>
  )
}
