import React, { useRef, useState } from 'react'
import { motion } from 'framer-motion'
import { UploadCloud, ScanLine, Loader2, CheckCircle2 } from 'lucide-react'
import { expenseApi } from '../api/client'

export default function ReceiptUpload({ onExtracted }) {
  const [dragging, setDragging] = useState(false)
  const [scanning, setScanning] = useState(false)
  const [note, setNote] = useState(null)
  const inputRef = useRef(null)

  const handleFile = async (file) => {
    if (!file) return
    setScanning(true)
    setNote(null)
    try {
      const { data } = await expenseApi.extractReceipt(file)
      if (data.success) {
        setNote({ type: 'success', text: `Extracted: ${data.vendor} · $${data.amount}` })
        onExtracted(data)
      } else {
        setNote({ type: 'info', text: data.message })
      }
    } catch (err) {
      setNote({ type: 'info', text: 'Could not scan this file — enter details manually below.' })
    } finally {
      setScanning(false)
    }
  }

  return (
    <div>
      <motion.div
        onDragOver={(e) => { e.preventDefault(); setDragging(true) }}
        onDragLeave={() => setDragging(false)}
        onDrop={(e) => { e.preventDefault(); setDragging(false); handleFile(e.dataTransfer.files?.[0]) }}
        onClick={() => inputRef.current?.click()}
        animate={{ scale: dragging ? 1.02 : 1, borderColor: dragging ? '#0F5132' : 'rgba(22,34,30,0.15)' }}
        className="flex cursor-pointer flex-col items-center justify-center rounded-xl2 border-2 border-dashed bg-paper-100 px-6 py-10 text-center transition-colors"
      >
        <input
          ref={inputRef}
          type="file"
          accept="image/*,.pdf"
          className="hidden"
          onChange={(e) => handleFile(e.target.files?.[0])}
        />
        <motion.div
          animate={scanning ? { rotate: 360 } : { y: [0, -4, 0] }}
          transition={scanning ? { duration: 1, repeat: Infinity, ease: 'linear' } : { duration: 2.5, repeat: Infinity }}
          className="mb-3 flex h-11 w-11 items-center justify-center rounded-full bg-ledger-600/10 text-ledger-600"
        >
          {scanning ? <Loader2 size={20} /> : <UploadCloud size={20} />}
        </motion.div>
        <p className="text-sm font-semibold text-ink-800">
          {scanning ? 'Scanning receipt with AI…' : 'Drop a receipt image here'}
        </p>
        <p className="mt-1 flex items-center gap-1 text-xs text-ink-400">
          <ScanLine size={11} /> or click to browse — AI reads vendor, amount &amp; date
        </p>
      </motion.div>

      {note && (
        <motion.div
          initial={{ opacity: 0, y: -6 }}
          animate={{ opacity: 1, y: 0 }}
          className={`mt-3 flex items-center gap-2 rounded-lg px-3 py-2 text-xs ${
            note.type === 'success'
              ? 'bg-ledger-600/10 text-ledger-600'
              : 'bg-gold-500/10 text-gold-500'
          }`}
        >
          {note.type === 'success' && <CheckCircle2 size={13} />}
          {note.text}
        </motion.div>
      )}
    </div>
  )
}
