import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getRagEvents } from '../../api/rag'
import type { RagEventCategory } from '../../types/subscription'

/**
 * RagLauncherScreen.kt — event-type cards + budget field, CTA →
 * rag_recommendations/{eventType}/{budget}.
 *
 * The cards are now driven by GET /rag/events, so they only offer event types
 * that actually have packages behind them (with real counts), instead of the
 * hardcoded list that used to include types with zero results.
 */

/** Emoji + gradient per known event id; unknown ids get a neutral fallback. */
const STYLES: Record<string, { emoji: string; color: string; budget: number }> = {
  event_wedding: { emoji: '💍', color: 'from-pink-400 to-rose-500', budget: 500000 },
  event_birthday: { emoji: '🎂', color: 'from-amber-400 to-orange-500', budget: 100000 },
  event_corporate: { emoji: '🏢', color: 'from-blue-400 to-indigo-500', budget: 250000 },
  event_party: { emoji: '🎉', color: 'from-purple-400 to-fuchsia-500', budget: 80000 },
  event_baby_shower: { emoji: '🍼', color: 'from-teal-400 to-cyan-500', budget: 60000 },
  event_graduation: { emoji: '🎓', color: 'from-emerald-400 to-green-500', budget: 70000 },
  event_anniversary: { emoji: '💞', color: 'from-rose-400 to-red-500', budget: 50000 },
  event_engagement: { emoji: '💐', color: 'from-violet-400 to-purple-500', budget: 120000 },
}

const FALLBACK = { emoji: '✨', color: 'from-gray-400 to-slate-500', budget: 150000 }

export default function AiLauncherPage() {
  const navigate = useNavigate()
  const [events, setEvents] = useState<RagEventCategory[]>([])
  const [loading, setLoading] = useState(true)
  const [selected, setSelected] = useState<RagEventCategory | null>(null)
  const [budget, setBudget] = useState('')

  useEffect(() => {
    let alive = true
    getRagEvents()
      .then((list) => {
        if (!alive) return
        const withPackages = list.filter((e) => (e.packageCount ?? 0) > 0)
        const usable = withPackages.length > 0 ? withPackages : list
        setEvents(usable)
        setSelected((cur) => cur ?? usable[0] ?? null)
      })
      .catch(() => {
        // Service down — keep the page usable with the known categories.
        if (!alive) return
        const fallback: RagEventCategory[] = Object.keys(STYLES).map((id) => ({
          id,
          name: id.replace('event_', '').replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase()),
          packageCount: 0,
        }))
        setEvents(fallback)
        setSelected((cur) => cur ?? fallback[0] ?? null)
      })
      .finally(() => alive && setLoading(false))
    return () => {
      alive = false
    }
  }, [])

  const styleOf = useMemo(
    () => (id: string) => STYLES[id] ?? FALLBACK,
    [],
  )

  function start() {
    if (!selected) return
    const suggested = styleOf(selected.id).budget
    const finalBudget = budget.trim() ? Number(budget) : suggested
    navigate('/client/ai/results', {
      state: { eventType: selected.id, eventName: selected.name, budget: finalBudget },
    })
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <button onClick={() => navigate('/client')} className="text-sm text-eventura-blue hover:underline">
          ← Back
        </button>
        <button
          onClick={() => navigate('/client/ai/chat')}
          className="rounded-full border border-eventura-blue/30 bg-white px-4 py-1.5 text-sm font-medium text-eventura-blue transition hover:bg-eventura-blue/5"
        >
          💬 Chat with the assistant
        </button>
      </div>

      <div className="text-center">
        <div className="text-5xl">🤖</div>
        <h1 className="mt-2 text-2xl font-bold text-gray-800">AI Smart Recommendations</h1>
        <p className="mt-1 text-sm text-gray-500">
          Pick your event type and budget — our AI finds the best matching packages
        </p>
      </div>

      {/* Event-type cards */}
      {loading ? (
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
          {[...Array(6)].map((_, i) => (
            <div key={i} className="h-28 animate-pulse rounded-2xl bg-gray-100" />
          ))}
        </div>
      ) : (
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
          {events.map((t) => {
            const s = styleOf(t.id)
            return (
              <button
                key={t.id}
                onClick={() => setSelected(t)}
                className={`rounded-2xl bg-gradient-to-br ${s.color} p-5 text-white shadow-md transition ${
                  selected?.id === t.id ? 'ring-4 ring-eventura-gold scale-[1.02]' : 'opacity-85 hover:opacity-100'
                }`}
              >
                <div className="text-3xl">{s.emoji}</div>
                <div className="mt-2 font-bold">{t.name}</div>
                <div className="text-xs opacity-90">
                  {t.packageCount > 0 ? `${t.packageCount} package${t.packageCount > 1 ? 's' : ''}` : 'Coming soon'}
                </div>
              </button>
            )
          })}
        </div>
      )}

      {/* Budget */}
      <div className="rounded-2xl border border-gray-100 bg-white p-5 shadow-sm">
        <label className="mb-1 block font-bold text-gray-800">Your budget (₹)</label>
        <input
          type="number"
          value={budget}
          onChange={(e) => setBudget(e.target.value)}
          placeholder="Enter your budget"
          className="w-full rounded-lg border border-gray-300 px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
        />
        {selected && (
          <p className="mt-2 text-xs text-gray-400">
            Leave empty to use the suggested budget of ₹
            {styleOf(selected.id).budget.toLocaleString('en-IN')} for {selected.name.toLowerCase()}
          </p>
        )}
      </div>

      <button
        onClick={start}
        disabled={!selected}
        className="w-full rounded-xl bg-eventura-blue py-3.5 font-semibold text-white transition hover:bg-eventura-blue-dark disabled:opacity-50"
      >
        Get Recommendations →
      </button>
    </div>
  )
}
