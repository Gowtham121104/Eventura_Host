import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getDashboardData, getSpecialOffers } from '../../api/packages'
import { getPackageBookings } from '../../api/bookings'
import { EmptyState, ErrorCard, Spinner, inr } from '../../components/ui'
import { resolveImageUrl } from '../../config/api'
import type { ClientDashboardData, SpecialOffer, EventType, Service, EventPackage } from '../../types/client'
import type { PackageBookingItem } from '../../types/booking'

/**
 * Home tab — mirrors EnhancedClientDashboardScreen HomeTab:
 * search bar, AI assistant section, event-type chips, featured packages,
 * services, special offers, recent bookings.
 * The app renders getSample*() here; this page uses the real API.
 */
export default function DashboardPage() {
  const navigate = useNavigate()
  const [data, setData] = useState<ClientDashboardData | null>(null)
  const [offers, setOffers] = useState<SpecialOffer[]>([])
  const [recent, setRecent] = useState<PackageBookingItem[]>([])
  const [search, setSearch] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  async function load() {
    setLoading(true)
    setError(null)
    try {
      const [dash, offs, rec] = await Promise.allSettled([getDashboardData(), getSpecialOffers(), getPackageBookings()])
      if (dash.status === 'fulfilled') setData(dash.value)
      else setError('Could not load dashboard data')
      if (offs.status === 'fulfilled') setOffers(offs.value)
      if (rec.status === 'fulfilled') setRecent(rec.value.slice(0, 5))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  if (loading) return <Spinner label="Loading your dashboard…" />
  if (error && !data) return <ErrorCard message={error} onRetry={load} />

  const eventTypes: EventType[] = data?.eventTypes ?? []
  const services: Service[] = data?.services ?? []
  const packages: EventPackage[] = (data?.packages ?? []).filter((p) =>
    search ? (p.name ?? '').toLowerCase().includes(search.toLowerCase()) : true,
  )

  return (
    <div className="space-y-8">
      {/* Search bar */}
      <input
        value={search}
        onChange={(e) => setSearch(e.target.value)}
        placeholder="Search events, packages, services..."
        className="w-full rounded-xl border border-gray-200 bg-white px-4 py-3 shadow-sm focus:outline-none focus:ring-2 focus:ring-eventura-blue"
      />

      {/* AI assistant section — mirrors AIAssistantSection(onAiClick) */}
      <button
        onClick={() => navigate('/client/ai')}
        className="flex w-full items-center gap-4 rounded-2xl bg-gradient-to-r from-eventura-blue to-blue-500 p-5 text-left text-white shadow-md transition hover:scale-[1.01]"
      >
        <span className="text-4xl">🤖</span>
        <span>
          <span className="block text-lg font-bold">AI Smart Recommendations</span>
          <span className="text-sm opacity-90">Tell us your event type & budget — get matched packages instantly</span>
        </span>
        <span className="ml-auto text-2xl">→</span>
      </button>

      {/* Event-type chips */}
      {eventTypes.length > 0 && (
        <section>
          <SectionTitle>Event Types</SectionTitle>
          <div className="flex flex-wrap gap-2">
            {eventTypes.map((t) => (
              <button
                key={t.id}
                onClick={() => navigate(`/client/packages?event_type=${encodeURIComponent(t.name ?? t.id)}`)}
                className="rounded-full border border-eventura-blue/30 bg-white px-4 py-2 text-sm font-medium text-eventura-blue transition hover:bg-eventura-blue hover:text-white"
              >
                {t.icon ? `${t.icon} ` : ''}
                {t.name ?? t.id}
              </button>
            ))}
          </div>
        </section>
      )}

      {/* Featured packages */}
      <section>
        <SectionTitle action={<Link to="/client/packages" className="text-sm text-eventura-blue hover:underline">View all</Link>}>
          Featured Packages
        </SectionTitle>
        {packages.length === 0 ? (
          <EmptyState icon="📦" title="No packages yet" subtitle="Packages added by organizers will appear here" />
        ) : (
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {packages.slice(0, 6).map((p) => (
              <PackageCard key={p.id} pkg={p} />
            ))}
          </div>
        )}
      </section>

      {/* Services */}
      {services.length > 0 && (
        <section>
          <SectionTitle>Services</SectionTitle>
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
            {services.slice(0, 8).map((s) => (
              <button
                key={s.id}
                onClick={() => navigate(`/client/services/${s.id}`)}
                className="rounded-xl border border-gray-100 bg-white p-4 text-left shadow-sm transition hover:border-eventura-blue/40 hover:shadow"
              >
                <div className="text-2xl">{serviceEmoji(s.category)}</div>
                <div className="mt-2 truncate text-sm font-semibold text-gray-800">{s.name}</div>
                <div className="text-xs text-gray-500">{s.category}</div>
              </button>
            ))}
          </div>
        </section>
      )}

      {/* Special offers */}
      {offers.length > 0 && (
        <section>
          <SectionTitle>Special Offers 🎉</SectionTitle>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            {offers.map((o) => (
              <div key={o.id} className="overflow-hidden rounded-xl border border-amber-200 bg-amber-50 shadow-sm">
                <div className="p-4">
                  <div className="flex items-start justify-between gap-2">
                    <h4 className="font-bold text-gray-800">{o.title}</h4>
                    <span className="rounded-full bg-amber-500 px-2 py-0.5 text-xs font-bold text-white">
                      {o.discount_percentage}% OFF
                    </span>
                  </div>
                  {o.description && <p className="mt-1 text-sm text-gray-600">{o.description}</p>}
                  <div className="mt-2 flex items-center justify-between text-sm">
                    <span className="text-gray-500">
                      {o.valid_until ? `Valid until ${new Date(o.valid_until).toLocaleDateString()}` : ''}
                    </span>
                    {o.package_id && (
                      <button
                        onClick={() => navigate(`/client/packages/${o.package_id}`)}
                        className="font-semibold text-eventura-blue hover:underline"
                      >
                        View package →
                      </button>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        </section>
      )}

      {/* Recent bookings */}
      <section>
        <SectionTitle action={<Link to="/client/bookings" className="text-sm text-eventura-blue hover:underline">My bookings</Link>}>
          Recent Bookings
        </SectionTitle>
        {recent.length === 0 ? (
          <EmptyState icon="📅" title="No bookings yet" subtitle="Book a package to see it here" />
        ) : (
          <div className="space-y-3">
            {recent.map((b) => (
              <button
                key={b.id}
                onClick={() => navigate(`/client/bookings/${b.id}`)}
                className="flex w-full items-center justify-between rounded-xl border border-gray-100 bg-white p-4 text-left shadow-sm transition hover:border-eventura-blue/40"
              >
                <div>
                  <div className="font-semibold text-gray-800">{b.package_name}</div>
                  <div className="text-sm text-gray-500">
          <div className="text-sm text-gray-500">{b.venue || 'Venue to be confirmed'}</div>
                  </div>
                </div>
                <div className="text-right">
                  <div className="font-bold text-gray-800">{inr(b.total_amount)}</div>
                  <span
                    className={`text-xs font-semibold ${
                      (b.status ?? '').toUpperCase() === 'CONFIRMED' ? 'text-emerald-600' : (b.status ?? '').toUpperCase() === 'PENDING' ? 'text-amber-600' : 'text-gray-500'
                    }`}
                  >
                    {b.status}
                  </span>
                </div>
              </button>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}

function SectionTitle({ children, action }: { children: React.ReactNode; action?: React.ReactNode }) {
  return (
    <div className="mb-3 flex items-center justify-between">
      <h2 className="text-lg font-bold text-gray-800">{children}</h2>
      {action}
    </div>
  )
}

export function PackageCard({ pkg }: { pkg: EventPackage }) {
  const navigate = useNavigate()
  return (
    <button
      onClick={() => navigate(`/client/packages/${pkg.id}`)}
      className="overflow-hidden rounded-xl border border-gray-100 bg-white text-left shadow-sm transition hover:-translate-y-0.5 hover:shadow-md"
    >
      <div className="h-36 w-full bg-gradient-to-br from-blue-100 to-eventura-blue/20">
        {pkg.image && <img src={resolveImageUrl(pkg.image)} alt={pkg.name} className="h-full w-full object-cover" />}
      </div>
      <div className="p-4">
        <div className="flex items-center justify-between">
          <span className="rounded-full bg-eventura-blue/10 px-2 py-0.5 text-xs font-semibold text-eventura-blue">
            {pkg.event_type ?? pkg.category ?? 'Package'}
          </span>
          {pkg.rating != null && (
            <span className="text-xs text-amber-500">★ {Number(pkg.rating).toFixed(1)}</span>
          )}
        </div>
        <h3 className="mt-2 truncate font-bold text-gray-800">{pkg.name}</h3>
        {pkg.description && <p className="mt-1 line-clamp-2 text-sm text-gray-500">{pkg.description}</p>}
        <div className="mt-2 flex items-center justify-between">
          <span className="text-lg font-bold text-eventura-blue">{inr(pkg.price)}</span>
          <span className="text-xs text-gray-400">{pkg.review_count ?? 0} reviews</span>
        </div>
      </div>
    </button>
  )
}

function serviceEmoji(category?: string): string {
  const map: Record<string, string> = {
    CATERING: '🍽️',
    DECORATION: '🌸',
    DJ: '🎧',
    PHOTOGRAPHY: '📸',
    VIDEOGRAPHY: '🎥',
    VENUE: '🏛️',
    ENTERTAINMENT: '🎭',
  }
  return map[(category ?? '').toUpperCase()] ?? '✨'
}
