import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { getPackages } from '../../api/packages'
import { EmptyState, ErrorCard, Spinner } from '../../components/ui'
import type { OrganizerPackage } from '../../types/organizer'
import { PackageCard } from './DashboardPage'

const FILTERS = ['All', 'Wedding', 'Birthday', 'Corporate Event', 'Party', 'Other'] as const

/** Packages tab — mirrors OrganizerPackagesScreen filter chips (All/Wedding/Birthday/…) over the client grid. */
export default function PackagesPage() {
  const [params, setParams] = useSearchParams()
  const [packages, setPackages] = useState<OrganizerPackage[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const active = params.get('event_type') ?? 'All'

  async function load(eventType?: string) {
    setLoading(true)
    setError(null)
    try {
      const res = await getPackages(eventType && eventType !== 'All' ? { event_type: eventType, per_page: 100 } : { per_page: 100 })
      if (res.success === false) throw new Error(res.message ?? 'Failed to load packages')
      setPackages(res.data ?? [])
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to load packages')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load(active)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [active])

  return (
    <div>
      <h1 className="mb-4 text-2xl font-bold text-gray-800">Event Packages</h1>

      {/* Filter chips */}
      <div className="mb-5 flex flex-wrap gap-2">
        {FILTERS.map((f) => (
          <button
            key={f}
            onClick={() => (f === 'All' ? setParams({}) : setParams({ event_type: f }))}
            className={`rounded-full px-4 py-1.5 text-sm font-medium transition ${
              active === f ? 'bg-eventura-blue text-white' : 'border border-gray-200 bg-white text-gray-600 hover:border-eventura-blue/40'
            }`}
          >
            {f}
          </button>
        ))}
      </div>

      {loading ? (
        <Spinner label="Loading packages…" />
      ) : error ? (
        <ErrorCard message={error} onRetry={() => load(active)} />
      ) : packages.length === 0 ? (
        <EmptyState icon="📦" title="No packages found" subtitle="Try a different category" />
      ) : (
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {packages.map((p) => (
            <PackageCard key={p.id} pkg={p} />
          ))}
        </div>
      )}
    </div>
  )
}
