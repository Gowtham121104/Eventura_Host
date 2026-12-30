import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { deleteService, getOrganizerServices, setServiceAvailability } from '../../api/organizer'
import { Spinner, ErrorCard, EmptyState, inr } from '../../components/ui'
import type { OrganizerService } from '../../types/organizer'

const CATEGORIES = ['All', 'PHOTOGRAPHY', 'CATERING', 'DECORATION', 'DJ', 'VIDEOGRAPHY', 'VENUE', 'ENTERTAINMENT']

/**
 * OrganizerServicesScreen.kt — search, category chips, status toggle, delete.
 * The app's delete is `// TODO`; here it calls the router's delete_service.
 */
export default function OrganizerServicesPage() {
  const navigate = useNavigate()
  const [services, setServices] = useState<OrganizerService[]>([])
  const [query, setQuery] = useState('')
  const [category, setCategory] = useState('All')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState<number | null>(null)

  const load = () => {
    setLoading(true)
    setError('')
    getOrganizerServices()
      .then(setServices)
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load services'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  const price = (s: OrganizerService) => s.basePrice ?? s.base_price ?? 0
  const active = (s: OrganizerService) => s.isActive ?? s.is_active ?? true

  const shown = services.filter((s) => {
    const matchesCat = category === 'All' || (s.category ?? '').toUpperCase() === category
    const matchesQuery =
      !query.trim() ||
      s.name.toLowerCase().includes(query.toLowerCase()) ||
      (s.description ?? '').toLowerCase().includes(query.toLowerCase())
    return matchesCat && matchesQuery
  })

  const toggle = async (svc: OrganizerService) => {
    setBusy(svc.id)
    try {
      const next = !active(svc)
      await setServiceAvailability(svc.id, next)
      setServices((prev) => prev.map((s) => (s.id === svc.id ? { ...s, isActive: next, is_active: next } : s)))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not update the service')
    } finally {
      setBusy(null)
    }
  }

  const remove = async (svc: OrganizerService) => {
    if (!window.confirm(`Delete "${svc.name}"? This cannot be undone.`)) return
    setBusy(svc.id)
    try {
      await deleteService(svc.id)
      setServices((prev) => prev.filter((s) => s.id !== svc.id))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not delete the service')
    } finally {
      setBusy(null)
    }
  }

  if (loading) return <Spinner label="Loading services…" />
  if (error) return <ErrorCard message={error} onRetry={load} />

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Services</h1>
          <p className="text-sm text-gray-500">{services.length} services offered.</p>
        </div>
        <Link
          to="/organizer/services/new"
          className="rounded-lg bg-eventura-blue px-4 py-2 text-sm font-semibold text-white hover:bg-eventura-blue-dark"
        >
          + New service
        </Link>
      </div>

      <input
        className="w-full rounded-lg border border-gray-200 px-4 py-2.5 text-sm outline-none focus:border-eventura-blue focus:ring-2 focus:ring-eventura-blue/20"
        placeholder="Search services"
        value={query}
        onChange={(e) => setQuery(e.target.value)}
      />

      <div className="flex flex-wrap gap-2">
        {CATEGORIES.map((c) => (
          <button
            key={c}
            onClick={() => setCategory(c)}
            className={`rounded-full px-3.5 py-1.5 text-sm font-medium transition ${
              category === c ? 'bg-eventura-blue text-white' : 'border border-gray-200 bg-white text-gray-600 hover:bg-gray-50'
            }`}
          >
            {c === 'All' ? 'All' : c.length <= 3 ? c : c.charAt(0) + c.slice(1).toLowerCase()}
          </button>
        ))}
      </div>

      {shown.length === 0 ? (
        <EmptyState icon="🧰" title="No services match" subtitle="Adjust the filters or add a new service." />
      ) : (
        <div className="space-y-3">
          {shown.map((svc) => (
            <div
              key={svc.id}
              className="flex flex-wrap items-center gap-4 rounded-xl border border-gray-100 bg-white p-4 shadow-sm"
            >
              <div className="min-w-0 flex-1">
                <div className="flex items-center gap-2">
                  <h3 className="font-semibold text-gray-800">{svc.name}</h3>
                  <span
                    className={`rounded-full px-2 py-0.5 text-[11px] font-semibold ${
                      active(svc) ? 'bg-emerald-100 text-emerald-700' : 'bg-gray-100 text-gray-500'
                    }`}
                  >
                    {active(svc) ? 'ACTIVE' : 'INACTIVE'}
                  </span>
                </div>
                <p className="mt-0.5 line-clamp-1 text-sm text-gray-500">{svc.description}</p>
                <p className="mt-1 text-xs text-gray-400">
                  {svc.category} · {inr(price(svc))} · ★ {Number(svc.avgRating ?? 0).toFixed(1)} ({svc.reviewCount ?? 0}{' '}
                  reviews)
                </p>
              </div>
              <div className="flex gap-2">
                <button
                  onClick={() => navigate(`/organizer/services/${svc.id}/edit`)}
                  className="rounded-lg border border-gray-200 px-3 py-1.5 text-sm font-medium text-gray-600 hover:bg-gray-50"
                >
                  Edit
                </button>
                <button
                  onClick={() => toggle(svc)}
                  disabled={busy === svc.id}
                  className="rounded-lg border border-gray-200 px-3 py-1.5 text-sm font-medium text-gray-600 hover:bg-gray-50 disabled:opacity-50"
                >
                  {active(svc) ? 'Disable' : 'Enable'}
                </button>
                <button
                  onClick={() => remove(svc)}
                  disabled={busy === svc.id}
                  className="rounded-lg border border-red-200 px-3 py-1.5 text-sm font-medium text-red-600 hover:bg-red-50 disabled:opacity-50"
                >
                  Delete
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
