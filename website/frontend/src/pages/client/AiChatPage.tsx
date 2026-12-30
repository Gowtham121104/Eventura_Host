import { useEffect, useRef, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { ragChat } from '../../api/rag'
import { Spinner, inr } from '../../components/ui'
import { resolveRagPackageId } from '../../lib/ragPackages'
import type { RagChatResponse } from '../../types/subscription'

/**
 * Conversational AI assistant over the Eventura corpus — POST {RAG}/rag/chat.
 * The server keeps short-term memory per sessionId, so the event type and
 * budget mentioned in an earlier turn carry into the next one.
 */

interface ChatState {
  eventType?: string
  eventName?: string
  budget?: string
}

interface Msg {
  id: number
  role: 'user' | 'assistant'
  text: string
  res?: RagChatResponse
}

const OPENERS = [
  'Best wedding packages under ₹2 lakhs',
  'What does a birthday party cost?',
  'Who does photography?',
  'Compare the top two packages',
  'How do I make a booking?',
]

export default function AiChatPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const state = (location.state as ChatState | null) ?? {}

  const [messages, setMessages] = useState<Msg[]>([
    {
      id: 0,
      role: 'assistant',
      text:
        "Hello! I'm the Eventura event assistant. Tell me what you're planning — the event type, your budget and roughly how many guests — and I'll pull together matching packages, services and vendors.",
    },
  ])
  const [input, setInput] = useState('')
  const [busy, setBusy] = useState(false)
  const [sessionId, setSessionId] = useState<string | null>(null)
  const nextId = useRef(1)
  const bottomRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth', block: 'end' })
  }, [messages, busy])

  async function send(text: string) {
    const message = text.trim()
    if (!message || busy) return
    setInput('')
    setMessages((m) => [...m, { id: nextId.current++, role: 'user', text: message }])
    setBusy(true)
    try {
      const res = await ragChat({
        message,
        sessionId,
        eventId: state.eventType
          ? state.eventType.startsWith('event_')
            ? state.eventType
            : `event_${state.eventType}`
          : null,
      })
      setSessionId(res.sessionId)
      setMessages((m) => [...m, { id: nextId.current++, role: 'assistant', text: res.reply, res }])
    } catch {
      setMessages((m) => [
        ...m,
        {
          id: nextId.current++,
          role: 'assistant',
          text: 'I could not reach the AI service. Make sure the RAG server is running on port 8000, then try again.',
        },
      ])
    } finally {
      setBusy(false)
    }
  }

  const lastSuggestions = [...messages].reverse().find((m) => m.role === 'assistant' && m.res)?.res?.suggestions ?? []

  /** Resolve the knowledge-base slug to a live catalogue id before navigating. */
  async function openPackage(p: { packageId: string; name?: string }) {
    const id = await resolveRagPackageId(p)
    if (id !== null) {
      navigate(`/client/packages/${id}`)
    } else {
      navigate('/client/packages')
    }
  }

  return (
    <div className="flex h-[calc(100vh-8rem)] flex-col">
      <div className="mb-3 flex items-center justify-between">
        <button onClick={() => navigate('/client/ai')} className="text-sm text-eventura-blue hover:underline">
          ← Back
        </button>
        <div className="text-xs text-gray-400">Eventura AI Assistant</div>
      </div>

      {/* Transcript */}
      <div className="flex-1 space-y-4 overflow-y-auto rounded-2xl border border-gray-100 bg-gray-50 p-4">
        {messages.map((m) => (
          <div key={m.id} className={m.role === 'user' ? 'flex justify-end' : 'flex justify-start'}>
            <div
              className={`max-w-[85%] rounded-2xl px-4 py-3 text-sm shadow-sm ${
                m.role === 'user'
                  ? 'bg-eventura-blue text-white'
                  : 'border border-gray-100 bg-white text-gray-700'
              }`}
            >
              {m.role === 'assistant' && m.res?.extracted && (
                <div className="mb-2 flex flex-wrap gap-1.5">
                  {m.res.extracted.eventId && (
                    <span className="rounded-full bg-eventura-blue/10 px-2 py-0.5 text-[10px] font-bold uppercase tracking-wide text-eventura-blue">
                      {m.res.extracted.eventId.replace('event_', '')}
                    </span>
                  )}
                  {typeof m.res.extracted.budget === 'number' && (
                    <span className="rounded-full bg-emerald-100 px-2 py-0.5 text-[10px] font-bold text-emerald-700">
                      ≤ {inr(m.res.extracted.budget)}
                    </span>
                  )}
                  {typeof m.res.extracted.guests === 'number' && (
                    <span className="rounded-full bg-amber-100 px-2 py-0.5 text-[10px] font-bold text-amber-700">
                      {m.res.extracted.guests} guests
                    </span>
                  )}
                </div>
              )}

              <div className="whitespace-pre-wrap leading-relaxed">{renderRich(m.text)}</div>

              {m.res?.notice && (
                <div className="mt-2 rounded-lg bg-amber-50 px-2 py-1.5 text-xs text-amber-700">ℹ️ {m.res.notice}</div>
              )}

              {m.res && (m.res.packages.length > 0 || m.res.services.length > 0 || m.res.vendors.length > 0) && (
                <div className="mt-3 space-y-2 border-t border-gray-100 pt-3">
                  {m.res.packages.map((p) => (
                    <ResultRow
                      key={`p-${p.packageId}`}
                      icon="📦"
                      title={p.name ?? 'Package'}
                      subtitle={p.description}
                      right={typeof p.price === 'number' ? inr(p.price) : undefined}
                      badge={p.recommended ? '⭐ TOP PICK' : undefined}
                      score={p.score}
                      onClick={() => openPackage(p)}
                    />
                  ))}
                  {m.res.services.map((s) => (
                    <ResultRow
                      key={`s-${s.serviceId}`}
                      icon="🧰"
                      title={s.name ?? 'Service'}
                      subtitle={s.description ?? s.category}
                      right={typeof s.basePrice === 'number' ? `from ${inr(s.basePrice)}` : undefined}
                      score={s.score}
                    />
                  ))}
                  {m.res.vendors.map((v) => (
                    <ResultRow
                      key={`v-${v.id ?? v.name}`}
                      icon="🤝"
                      title={v.name ?? 'Vendor'}
                      subtitle={[v.category, v.location].filter(Boolean).join(' · ')}
                      right={typeof v.price === 'number' ? inr(v.price) : undefined}
                      score={v.score}
                    />
                  ))}
                </div>
              )}
            </div>
          </div>
        ))}

        {busy && (
          <div className="flex justify-start">
            <div className="rounded-2xl border border-gray-100 bg-white px-4 py-3 shadow-sm">
              <Spinner label="Thinking…" />
            </div>
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      {/* Suggestion chips */}
      {lastSuggestions.length > 0 && !busy && (
        <div className="mt-3 flex flex-wrap gap-2">
          {lastSuggestions.map((s) => (
            <button
              key={s}
              onClick={() => send(s)}
              className="rounded-full border border-eventura-blue/30 bg-white px-3 py-1.5 text-xs text-eventura-blue transition hover:bg-eventura-blue/5"
            >
              {s}
            </button>
          ))}
        </div>
      )}
      {messages.length === 1 && (
        <div className="mt-3 flex flex-wrap gap-2">
          {OPENERS.map((s) => (
            <button
              key={s}
              onClick={() => send(s)}
              className="rounded-full border border-gray-200 bg-white px-3 py-1.5 text-xs text-gray-600 transition hover:border-eventura-blue/40 hover:text-eventura-blue"
            >
              {s}
            </button>
          ))}
        </div>
      )}

      {/* Composer */}
      <form
        onSubmit={(e) => {
          e.preventDefault()
          send(input)
        }}
        className="mt-3 flex gap-2"
      >
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask about packages, prices, services or bookings…"
          className="flex-1 rounded-xl border border-gray-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
        />
        <button
          type="submit"
          disabled={busy || !input.trim()}
          className="rounded-xl bg-eventura-blue px-5 font-semibold text-white transition hover:bg-eventura-blue-dark disabled:opacity-50"
        >
          Send
        </button>
      </form>
    </div>
  )
}

/* ---------------------------------------------------------------
   Result rows embedded in assistant replies
   --------------------------------------------------------------- */
function ResultRow({
  icon,
  title,
  subtitle,
  right,
  badge,
  score,
  onClick,
}: {
  icon: string
  title: string
  subtitle?: string
  right?: string
  badge?: string
  score?: number
  onClick?: () => void
}) {
  const Tag = onClick ? 'button' : 'div'
  return (
    <Tag
      onClick={onClick}
      className={`flex w-full items-center gap-3 rounded-lg border border-gray-100 bg-gray-50 p-2.5 text-left ${
        onClick ? 'transition hover:border-eventura-blue/40 hover:bg-white' : ''
      }`}
    >
      <span className="text-lg">{icon}</span>
      <span className="min-w-0 flex-1">
        <span className="flex items-center gap-1.5">
          <span className="truncate text-xs font-bold text-gray-800">{title}</span>
          {badge && (
            <span className="rounded-full bg-emerald-100 px-1.5 py-0.5 text-[9px] font-bold text-emerald-700">
              {badge}
            </span>
          )}
          {typeof score === 'number' && score > 0 && (
            <span className="rounded-full bg-eventura-blue/10 px-1.5 py-0.5 text-[9px] font-bold text-eventura-blue">
              {Math.round(score * 100)}%
            </span>
          )}
        </span>
        {subtitle && <span className="mt-0.5 block truncate text-[11px] text-gray-500">{subtitle}</span>}
      </span>
      {right && <span className="shrink-0 text-xs font-bold text-eventura-blue">{right}</span>}
    </Tag>
  )
}

/* ---------------------------------------------------------------
   Lightweight rich-text renderer: **bold**, bullets, numbered steps
   and markdown tables produced by the compare/price replies.
   --------------------------------------------------------------- */
function renderRich(text: string) {
  const lines = text.split('\n')
  const nodes: React.ReactNode[] = []
  let table: string[] = []
  let key = 0

  const flushTable = () => {
    if (table.length === 0) return
    const rows = table.filter((r) => !/^\|[\s\-:|]+\|$/.test(r.trim()))
    const cells = rows.map((r) => r.replace(/^\||\|$/g, '').split('|').map((c) => c.trim()))
    nodes.push(
      <div key={`t-${key++}`} className="my-2 overflow-x-auto">
        <table className="w-full border-collapse text-xs">
          <thead>
            <tr>
              {cells[0]?.map((c, i) => (
                <th key={i} className="border border-gray-200 bg-gray-50 px-2 py-1 text-left font-bold">
                  {inline(c)}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {cells.slice(1).map((row, ri) => (
              <tr key={ri}>
                {row.map((c, i) => (
                  <td key={i} className="border border-gray-200 px-2 py-1">
                    {inline(c)}
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>,
    )
    table = []
  }

  for (const raw of lines) {
    const line = raw.trimEnd()
    if (line.trim().startsWith('|')) {
      table.push(line)
      continue
    }
    flushTable()

    if (line.trim() === '') {
      nodes.push(<div key={`b-${key++}`} className="h-2" />)
      continue
    }
    if (/^\s*[-•]\s+/.test(line)) {
      nodes.push(
        <div key={`l-${key++}`} className="flex gap-2">
          <span className="text-eventura-blue">•</span>
          <span>{inline(line.replace(/^\s*[-•]\s+/, ''))}</span>
        </div>,
      )
      continue
    }
    if (/^\s*\d+\.\s+/.test(line)) {
      const m = line.match(/^\s*(\d+)\.\s+(.*)$/)!
      nodes.push(
        <div key={`n-${key++}`} className="flex gap-2">
          <span className="font-bold text-eventura-blue">{m[1]}.</span>
          <span>{inline(m[2])}</span>
        </div>,
      )
      continue
    }
    nodes.push(<div key={`p-${key++}`}>{inline(line)}</div>)
  }
  flushTable()
  return nodes
}

/** **bold** and *italic* spans inside a single line. */
function inline(text: string) {
  const parts = text.split(/(\*\*[^*]+\*\*|\*[^*]+\*)/g)
  return parts.map((part, i) => {
    if (part.startsWith('**') && part.endsWith('**')) {
      return (
        <strong key={i} className="font-bold text-gray-900">
          {part.slice(2, -2)}
        </strong>
      )
    }
    if (part.startsWith('*') && part.endsWith('*') && part.length > 2) {
      return (
        <em key={i} className="italic">
          {part.slice(1, -1)}
        </em>
      )
    }
    return <span key={i}>{part}</span>
  })
}
