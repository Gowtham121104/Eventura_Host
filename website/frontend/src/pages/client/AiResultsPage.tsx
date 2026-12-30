import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { getRecommendations, getAiRecommendations } from '../../api/rag'
import { ErrorCard, Spinner, inr } from '../../components/ui'
import { useAuth } from '../../context/AuthContext'
import { resolveRagPackageId } from '../../lib/ragPackages'
import type { RagPackage, RagResponse, AIRecommendationResponse, PackageRecommendation } from '../../types/subscription'

interface AiState {
  eventType: string
  eventName: string
  budget: number
}

/**
 * RagRecommendationScreen.kt — free-text query + budget field, results from
 * POST {RAG}/rag/recommend (primary) + ai_recommendations.php (secondary scored tab).
 * Result cards → package_details.
 */
export default function AiResultsPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const { user } = useAuth()
  const initial = (location.state as AiState | null) ?? { eventType: 'wedding', eventName: 'Wedding', budget: 250000 }

  const [eventType] = useState(initial.eventType)
  const [query, setQuery] = useState(`Best ${initial.eventName.toLowerCase()} packages under ₹${initial.budget.toLocaleString('en-IN')}`)
  const [budget, setBudget] = useState(String(initial.budget))
  const [tab, setTab] = useState<'rag' | 'ai'>('rag')

  const [rag, setRag] = useState<RagResponse | null>(null)
  const [ai, setAi] = useState<AIRecommendationResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [unavailable, setUnavailable] = useState<string | null>(null)

  async function run() {
    setLoading(true)
    setError(null)
    try {
      // Primary: the Python RAG service (proven working from the emulator)
      const res = await getRecommendations({
        query,
        eventId: eventType.startsWith('event_') ? eventType : `event_${eventType}`,
        // null (not 0) when empty — a 0 budget used to filter out every package.
        budget: budget.trim() ? Number(budget) : null,
        recommendedPackagesOnly: false,
      })
      setRag(res)
    } catch (e) {
      setError(
        e instanceof Error && e.message
          ? `The AI service is unavailable right now. ${e.message}`
          : 'The AI service is unavailable right now. Please try again in a moment.',
      )
    } finally {
      setLoading(false)
    }
  }

  // Secondary: the PHP ai_recommendations endpoint (loaded lazily when the tab is picked)
  async function loadAi() {
    if (ai || !user) return
    try {
      const res = await getAiRecommendations({
        user_id: user.id,
        // The launcher now sends the canonical id ("event_wedding"); the PHP
        // endpoint expects the bare type ("wedding").
        event_type: eventType.replace(/^event_/, ''),
        budget: Number(budget) || 0,
      })
      setAi(res)
    } catch {
      setAi({ success: false, message: 'AI scoring is temporarily unavailable. Please try again shortly.' })
    }
  }

  useEffect(() => {
    run()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  /**
   * RAG ids are knowledge-base slugs; the catalogue uses numeric ids.
   * Resolve first so a result never lands on a "package not found" screen.
   */
  async function openRagPackage(p: RagPackage) {
    const id = await resolveRagPackageId(p)
    if (id !== null) {
      navigate(`/client/packages/${id}`)
    } else {
      setUnavailable(p.name ?? 'This package')
    }
  }

  const ragPackages: RagPackage[] = rag?.packages ?? []
  const aiPackages: PackageRecommendation[] = ai?.recommendations?.packages ?? []

  return (
    <div className="space-y-6">
      <button onClick={() => navigate('/client/ai')} className="text-sm text-eventura-blue hover:underline">
        ← Change event type
      </button>

      {/* Query + budget inputs */}
      <div className="space-y-3 rounded-2xl border border-gray-100 bg-white p-5 shadow-sm">
        <div>
          <label className="mb-1 block text-sm font-medium text-gray-700">Describe your requirements</label>
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            className="w-full rounded-lg border border-gray-300 px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
          />
        </div>
        <div className="flex gap-3">
          <div className="flex-1">
            <label className="mb-1 block text-sm font-medium text-gray-700">Budget (₹)</label>
            <input
              type="number"
              value={budget}
              onChange={(e) => setBudget(e.target.value)}
              className="w-full rounded-lg border border-gray-300 px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
            />
          </div>
          <button
            onClick={run}
            className="mt-6 rounded-lg bg-eventura-blue px-6 py-2.5 font-semibold text-white hover:bg-eventura-blue-dark"
          >
            🔍 Search
          </button>
        </div>
      </div>

      {/* Tabs: RAG service / PHP AI endpoint */}
      <div className="flex gap-2">
        <TabBtn active={tab === 'rag'} onClick={() => setTab('rag')}>
          🧠 RAG Recommendations {rag && `(${ragPackages.length})`}
        </TabBtn>
        <TabBtn
          active={tab === 'ai'}
          onClick={() => {
            setTab('ai')
            loadAi()
          }}
        >
          ⚡ AI Scoring {ai && `(${aiPackages.length})`}
        </TabBtn>
      </div>

      {/* Assistant shortcut */}
      <button
        onClick={() => navigate('/client/ai/chat', { state: { eventType, eventName: initial.eventName, budget } })}
        className="flex w-full items-center justify-between rounded-xl border border-eventura-blue/20 bg-eventura-blue/5 p-4 text-left transition hover:border-eventura-blue/40 hover:bg-eventura-blue/10"
      >
        <div>
          <div className="font-semibold text-eventura-blue">Ask the AI assistant</div>
          <div className="text-sm text-gray-500">
            Follow-up questions in plain language — “what’s cheaper?”, “compare the top two”
          </div>
        </div>
        <span className="text-xl">💬</span>
      </button>

      {loading ? (
        <Spinner label="Asking the AI…" />
      ) : error ? (
        <ErrorCard message={error} onRetry={run} />
      ) : tab === 'rag' ? (
        ragPackages.length === 0 ? (
          <div className="rounded-xl bg-white p-6 text-center text-sm text-gray-500 shadow-sm">
            No packages matched your query — try a higher budget or different wording.
          </div>
        ) : (
          <div className="space-y-4">
            {unavailable && (
              <div className="flex items-start justify-between gap-3 rounded-xl border border-blue-200 bg-blue-50 p-3 text-sm text-blue-800">
                <span>
                  <strong>{unavailable}</strong> is part of the AI knowledge base and isn’t open for booking yet —
                  browse the live catalogue to reserve a similar package.
                </span>
                <button onClick={() => navigate('/client/packages')} className="shrink-0 font-semibold underline">
                  Browse
                </button>
              </div>
            )}
            {rag?.notice && (
              <div className="rounded-xl border border-amber-200 bg-amber-50 p-3 text-sm text-amber-800">
                ℹ️ {rag.notice}
              </div>
            )}
            <p className="text-sm text-gray-500">
              {ragPackages.filter((p) => p.recommended).length} recommended of {ragPackages.length} matches
              {rag?.counts ? ` · ${rag.counts.services} related services` : ''}
            </p>
            {ragPackages.map((p) => (
              <div
                key={p.packageId}
                role="button"
                tabIndex={0}
                onClick={() => openRagPackage(p)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault()
                    openRagPackage(p)
                  }
                }}
                className="flex w-full cursor-pointer items-center gap-4 rounded-xl border border-gray-100 bg-white p-4 text-left shadow-sm transition hover:border-eventura-blue/50 hover:shadow focus:outline-none focus:ring-2 focus:ring-eventura-blue"
              >
                <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-eventura-blue/10 text-xl">
                  📦
                </div>
                <div className="flex-1">
                  <div className="flex items-center gap-2">
                    <span className="font-bold text-gray-800">{p.name}</span>
                    {p.recommended && (
                      <span className="rounded-full bg-emerald-100 px-2 py-0.5 text-[10px] font-bold text-emerald-700">
                        ⭐ TOP PICK
                      </span>
                    )}
                    {typeof p.score === 'number' && p.score > 0 && (
                      <span className="rounded-full bg-eventura-blue/10 px-2 py-0.5 text-[10px] font-bold text-eventura-blue">
                        {Math.round(p.score * 100)}% match
                      </span>
                    )}
                  </div>
                  {p.description && <p className="line-clamp-1 text-sm text-gray-500">{p.description}</p>}
                  <div className="mt-1 flex items-center gap-3 text-xs text-gray-400">
                    {/* Static rating — StarRating renders buttons, which can't nest here */}
                    <span className="text-amber-500" aria-label={`Rated ${(p.rating ?? 0).toFixed(1)} out of 5`}>
                      ★ {(p.rating ?? 0).toFixed(1)}
                    </span>
                    <span>{p.reviewCount ?? 0} reviews</span>
                  </div>
                </div>
                <div className="text-right">
                  <div className="font-bold text-eventura-blue">{inr(p.price)}</div>
                  <span className="text-xs text-gray-400">View →</span>
                </div>
              </div>
            ))}

            {/* Related services from the same retrieval pass */}
            {(rag?.services?.length ?? 0) > 0 && (
              <div className="rounded-xl border border-gray-100 bg-white p-4 shadow-sm">
                <div className="mb-2 text-sm font-bold text-gray-700">Related services</div>
                <div className="flex flex-wrap gap-2">
                  {rag!.services.map((s) => (
                    <span
                      key={s.serviceId}
                      className="rounded-full border border-gray-200 bg-gray-50 px-3 py-1 text-xs text-gray-600"
                    >
                      {s.name}
                      {typeof s.basePrice === 'number' && ` · from ${inr(s.basePrice)}`}
                    </span>
                  ))}
                </div>
              </div>
            )}
          </div>
        )
      ) : !ai ? (
        <Spinner label="Scoring packages…" />
      ) : ai.success === false ? (
        <ErrorCard message={ai.message ?? 'Unable to score recommendations right now.'} onRetry={loadAi} />
      ) : aiPackages.length === 0 ? (
        <div className="rounded-xl bg-white p-6 text-center text-sm text-gray-500 shadow-sm">No scored recommendations.</div>
      ) : (
        <div className="space-y-4">
          {aiPackages.map((rec, i) => (
            <button
              key={i}
              onClick={() => navigate(`/client/packages/${rec.packageDetails.id ?? rec.packageDetails.packageId}`)}
              className="w-full rounded-xl border border-gray-100 bg-white p-4 text-left shadow-sm transition hover:border-eventura-blue/50"
            >
              <div className="flex items-center justify-between">
                <span className="font-bold text-gray-800">{rec.packageDetails.name}</span>
                <span className="rounded-full bg-eventura-blue px-3 py-1 text-xs font-bold text-white">
                  {rec.score.toFixed(1)}% match
                </span>
              </div>
              <div className="mt-1 flex items-center justify-between text-sm">
                <span className="text-gray-500">{inr(rec.packageDetails.price)}</span>
              </div>
              {rec.matchReasons && rec.matchReasons.length > 0 && (
                <ul className="mt-2 space-y-1">
                  {rec.matchReasons.map((r, j) => (
                    <li key={j} className="text-xs text-gray-500">• {r}</li>
                  ))}
                </ul>
              )}
              {rec.aiExplanation && <p className="mt-2 text-sm text-gray-600 italic">“{rec.aiExplanation}”</p>}
            </button>
          ))}
        </div>
      )}
    </div>
  )
}

function TabBtn({ active, onClick, children }: { active: boolean; onClick: () => void; children: React.ReactNode }) {
  return (
    <button
      onClick={onClick}
      className={`rounded-full px-4 py-2 text-sm font-medium transition ${
        active ? 'bg-gray-900 text-white' : 'border border-gray-200 bg-white text-gray-600 hover:border-gray-300'
      }`}
    >
      {children}
    </button>
  )
}
