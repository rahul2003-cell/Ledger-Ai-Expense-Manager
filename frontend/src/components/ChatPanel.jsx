import React, { useEffect, useRef, useState } from 'react'
import { motion, AnimatePresence } from 'framer-motion'
import { Send, Sparkles, MessageCircle } from 'lucide-react'
import { chatApi } from '../api/client'

const SUGGESTIONS = [
  'How much did I spend on Travel this month?',
  'What did I spend on Software last month?',
  'Total spend this month',
]

export default function ChatPanel() {
  const [messages, setMessages] = useState([
    { role: 'assistant', content: "Ask me about your spending — try \"How much did I spend on Travel this month?\"" },
  ])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const scrollRef = useRef(null)

  useEffect(() => {
    scrollRef.current?.scrollTo({ top: scrollRef.current.scrollHeight, behavior: 'smooth' })
  }, [messages, loading])

  const send = async (text) => {
    const question = text ?? input
    if (!question.trim() || loading) return
    setMessages((m) => [...m, { role: 'user', content: question }])
    setInput('')
    setLoading(true)
    try {
      const { data } = await chatApi.ask(question)
      setMessages((m) => [...m, { role: 'assistant', content: data.reply }])
    } catch (err) {
      setMessages((m) => [...m, { role: 'assistant', content: "Sorry, I couldn't process that — try rephrasing." }])
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex h-full flex-col rounded-xl2 border border-ink-900/8 bg-white shadow-paper">
      <div className="flex items-center gap-2 border-b border-ink-900/8 px-5 py-4">
        <MessageCircle size={16} className="text-ledger-600" />
        <p className="font-display text-sm font-semibold text-ink-900">Ask about your spending</p>
      </div>

      <div ref={scrollRef} className="flex-1 space-y-3 overflow-y-auto px-5 py-4" style={{ maxHeight: 360 }}>
        <AnimatePresence initial={false}>
          {messages.map((m, i) => (
            <motion.div
              key={i}
              initial={{ opacity: 0, y: 8 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.25 }}
              className={`flex ${m.role === 'user' ? 'justify-end' : 'justify-start'}`}
            >
              <div
                className={`max-w-[80%] rounded-2xl px-4 py-2.5 text-sm leading-relaxed ${
                  m.role === 'user'
                    ? 'rounded-br-sm bg-ledger-600 text-white'
                    : 'rounded-bl-sm bg-paper-200 text-ink-800'
                }`}
              >
                {m.content}
              </div>
            </motion.div>
          ))}
        </AnimatePresence>

        {loading && (
          <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} className="flex justify-start">
            <div className="flex items-center gap-1.5 rounded-2xl rounded-bl-sm bg-paper-200 px-4 py-3">
              {[0, 1, 2].map((i) => (
                <motion.span
                  key={i}
                  className="h-1.5 w-1.5 rounded-full bg-ink-400"
                  animate={{ opacity: [0.3, 1, 0.3] }}
                  transition={{ duration: 1, repeat: Infinity, delay: i * 0.15 }}
                />
              ))}
            </div>
          </motion.div>
        )}
      </div>

      {messages.length <= 1 && (
        <div className="flex flex-wrap gap-2 px-5 pb-3">
          {SUGGESTIONS.map((s) => (
            <button
              key={s}
              onClick={() => send(s)}
              className="rounded-full border border-ledger-600/25 bg-ledger-600/5 px-3 py-1.5 text-[11px] font-medium text-ledger-600 transition-colors hover:bg-ledger-600/10"
            >
              {s}
            </button>
          ))}
        </div>
      )}

      <form
        onSubmit={(e) => { e.preventDefault(); send() }}
        className="flex items-center gap-2 border-t border-ink-900/8 px-4 py-3"
      >
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask a question about your spend…"
          className="flex-1 rounded-lg border border-ink-900/10 bg-paper-100 px-3.5 py-2.5 text-sm text-ink-900 placeholder-ink-400 outline-none focus:border-ledger-500"
        />
        <button
          type="submit"
          disabled={loading || !input.trim()}
          className="flex h-10 w-10 flex-shrink-0 items-center justify-center rounded-lg bg-ledger-600 text-white transition-colors hover:bg-ledger-500 disabled:opacity-40"
        >
          {loading ? <Sparkles size={16} className="animate-pulse" /> : <Send size={15} />}
        </button>
      </form>
    </div>
  )
}
