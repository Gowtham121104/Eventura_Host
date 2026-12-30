import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getOrganizerPackages, updatePackage } from '../../api/organizer'
import { Spinner, ErrorCard, EmptyState, inr, StatusChip } from '../../components/ui'
import { resolveImageUrl } from '../../config/api'
import type { OrganizerPackage } from '../../types/organizer'

const EVENT_TYPES = ['Wedding', 'Birthday', 'Corporate', 'Party', 'Anniversary', 'Graduation']

/** OrganizerPackagesScreen.kt — package list + type filter chips. */
export default function OrganizerPackagesPage() {
  const navigate = useNavigate()
  const [packages, setPackages] = useState<OrganizerPackage[]>([])
  const [filter, setFilter] = useState('All')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState<number | null>(null)

  const load = () => {
    setLoading(true)
    setError('')
    getOrganizerPackages({ per_page: 100 })
      .then((r) => setPackages(r.data ?? []))
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load packages'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  // Package event_type values are free text ("Corporate Event"), so compare on a
  // normalised prefix rather than exact equality — otherwise the Corporate chip
  // silently shows nothing.
  const norm = (v?: string) => (v ?? '').toLowerCase().replace(/[^a-z]/g, '')
  const shown =
    filter === 'All'
      ? packages
      : packages.filter((p) => {
          const t = norm(p.event_type ?? p.category)
          const f = norm(filter)
          return t === f || t.startsWith(f) || f.startsWith(t)
        })

  // Packages have no DELETE endpoint — the app's delete is a // TODO too, so we
  // toggle status instead (update_package.php writes the `status` column).
  const toggleStatus = async (pkg: OrganizerPackage) => {
    setBusy(pkg.id)
    try {
      const next = (pkg.status ?? 'active') === 'active' ? 'inactive' : 'active'
      await updatePackage({
        id: pkg.id,
        name: pkg.name,
        description: pkg.description ?? '',
        price: pkg.price,
        event_type: pkg.event_type ?? pkg.category ?? 'Other',
        status: next,
        image: pkg.image ?? '',
      })
      setPackages((prev) => prev.map((p) => (p.id === pkg.id ? { ...p, status: next } : p)))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not update the package')
    } finally {
      setBusy(null)
    }
  }

  if (loading) return <Spinner label="Loading packages…" />
  if (error) return <ErrorCard message={error} onRetry={load} />

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Packages</h1>
          <p className="text-sm text-gray-500">{packages.length} packages across all event types.</p>
        </div>
        <Link
          to="/organizer/packages/new"
          className="rounded-lg bg-eventura-blue px-4 py-2 text-sm font-semibold text-white hover:bg-eventura-blue-dark"
        >
          + New package
        </Link>
      </div>

      <div className="flex flex-wrap gap-2">
        {['All', ...EVENT_TYPES].map((t) => (
          <button
            key={t}
            onClick={() => setFilter(t)}
            className={`rounded-full px-3.5 py-1.5 text-sm font-medium transition ${
              filter === t ? 'bg-eventura-blue text-white' : 'border border-gray-200 bg-white text-gray-600 hover:bg-gray-50'
            }`}
          >
            {t}
          </button>
        ))}
      </div>

      {shown.length === 0 ? (
        <EmptyState
          icon="📦"
          title="No packages here yet"
          subtitle="Create your first package to start taking bookings."
        />
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {shown.map((pkg) => (
            <article key={pkg.id} className="overflow-hidden rounded-xl border border-gray-100 bg-white shadow-sm">
              <button onClick={() => navigate(`/organizer/packages/${pkg.id}/edit`)} className="block w-full text-left">
                <div className="h-32 w-full bg-gray-100">
                  {pkg.image && (
                    <img src={resolveImageUrl(pkg.image)} alt="" className="h-full w-full object-cover" loading="lazy" />
                  )}
                </div>
                <div className="p-4">
                  <div className="flex items-start justify-between gap-2">
                    <h3 className="font-semibold text-gray-800">{pkg.name}</h3>
                    <StatusChip status={pkg.status} />
                  </div>
                  <p className="mt-1 line-clamp-2 text-sm text-gray-500">{pkg.description}</p>
                  <div className="mt-3 flex items-center justify-between">
                    <span className="font-bold text-eventura-blue">{inr(pkg.price)}</span>
                    <span className="text-xs text-gray-500">
                      {pkg.event_type ?? pkg.category ?? 'General'} · ★ {Number(pkg.rating ?? 0).toFixed(1)} (
                      {pkg.review_count ?? 0})
                    </span>
                  </div>
                </div>
              </button>
              <div className="flex gap-2 border-t border-gray-100 p-3">
                <button
                  onClick={() => navigate(`/organizer/packages/${pkg.id}/edit`)}
                  className="flex-1 rounded-lg border border-gray-200 py-1.5 text-sm font-medium text-gray-600 hover:bg-gray-50"
                >
                  Edit
                </button>
                <button
                  onClick={() => toggleStatus(pkg)}
                  disabled={busy === pkg.id}
                  className="flex-1 rounded-lg border border-gray-200 py-1.5 text-sm font-medium text-gray-600 hover:bg-gray-50 disabled:opacity-50"
                >
                  {busy === pkg.id ? 'Saving…' : (pkg.status ?? 'active') === 'active' ? 'Deactivate' : 'Activate'}
                </button>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  )
}
