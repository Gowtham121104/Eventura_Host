import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getOrganizerStats, getPendingBookings, getEvents, getOrganizerPackages } from '../../api/organizer'
import { Spinner, ErrorCard, StatCard, inr, StatusChip } from '../../components/ui'
import type { OrganizerStats } from '../../types/organizer'
import type { Booking } from '../../types/booking'
import type { OrganizerEventRow } from '../../api/organizer'
import type { OrganizerPackage } from '../../types/organizer'

/**
 * Organizer dashboard — mirrors EnhancedOrganizerDashboardScreen.kt:
 * revenue card, stats grid, quick actions, upcoming events, recent activity.
 * The app hardcodes several of these tiles; here every number is fetched.
 */
export default function OrganizerDashboardPage() {
  const navigate = useNavigate()
  const [stats, setStats] = useState<OrganizerStats | null>(null)
  const [pending, setPending] = useState<Booking[]>([])
  const [events, setEvents] = useState<OrganizerEventRow[]>([])
  const [packages, setPackages] = useState<OrganizerPackage[]>([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  const load = () => {
    setLoading(true)
    setError('')
    Promise.all([
      getOrganizerStats().catch(() => null),
      getPendingBookings().catch(() => [] as Booking[]),
      getEvents().catch(() => [] as OrganizerEventRow[]),
      getOrganizerPackages({ per_page: 50 }).catch(() => ({ data: [] }) as { data: OrganizerPackage[] }),
    ])
      .then(([s, b, e, p]) => {
        setStats(s)
        setPending(b)
        setEvents(e)
        setPackages(p.data ?? [])
      })
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load the dashboard'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  if (loading) return <Spinner label="Loading dashboard…" />
  if (error) return <ErrorCard message={error} onRetry={load} />

  const upcoming = events
    .filter((e) => e.status !== 'completed' && e.status !== 'cancelled')
    .sort((a, b) => (a.event_date ?? '').localeCompare(b.event_date ?? ''))
    .slice(0, 4)

  const quickActions = [
    { label: 'New package', icon: '📦', to: '/organizer/packages/new' },
    { label: 'New service', icon: '🧰', to: '/organizer/services/new' },
    { label: 'New event', icon: '📅', to: '/organizer/events/new' },
    { label: 'Add venue', icon: '🏛️', to: '/organizer/venues' },
  ]

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
          <p className="text-sm text-gray-500">Everything happening across your events.</p>
        </div>
        <Link
          to="/organizer/bookings"
          className="rounded-lg bg-eventura-blue px-4 py-2 text-sm font-semibold text-white hover:bg-eventura-blue-dark"
        >
          Review bookings{pending.length > 0 ? ` (${pending.length})` : ''}
        </Link>
      </div>

      {/* Revenue card — mirrors the gradient revenue header in the app */}
      <div className="rounded-xl bg-gradient-to-r from-eventura-blue to-blue-400 p-6 text-white shadow-sm">
        <p className="text-sm opacity-80">Total revenue</p>
        <p className="mt-1 text-3xl font-bold">{inr(stats?.totalRevenue ?? 0)}</p>
        <div className="mt-4 flex flex-wrap gap-6 text-sm">
          <span>
            This month <strong>{inr(stats?.monthRevenue ?? 0)}</strong>
          </span>
          <span>
            Bookings this month <strong>{stats?.monthBookings ?? 0}</strong>
          </span>
        </div>
      </div>

      {/* Stats grid */}
      <div className="grid grid-cols-2 gap-3 md:grid-cols-3 xl:grid-cols-4">
        <StatCard label="Events" value={stats?.totalEvents ?? 0} icon="📅" />
        <StatCard label="Total bookings" value={stats?.totalBookings ?? 0} icon="📝" />
        <StatCard label="Active" value={stats?.activeBookings ?? 0} icon="✅" accent="green" />
        <StatCard label="Pending" value={stats?.pendingBookings ?? 0} icon="⏳" accent="amber" />
        <StatCard label="Completed" value={stats?.completedBookings ?? 0} icon="🏁" accent="purple" />
        <StatCard label="Services" value={stats?.totalServices ?? 0} icon="🧰" />
        <StatCard label="Packages" value={packages.length} icon="📦" accent="green" />
        <StatCard label="Tasks today" value={stats?.activeTasksToday ?? 0} icon="☑️" accent="amber" />
      </div>

      {/* Quick actions */}
      <section>
        <h2 className="mb-3 text-sm font-semibold uppercase tracking-wide text-gray-500">Quick actions</h2>
        <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
          {quickActions.map((a) => (
            <button
              key={a.label}
              onClick={() => navigate(a.to)}
              className="rounded-xl border border-gray-100 bg-white p-4 text-left shadow-sm transition hover:border-eventura-blue hover:shadow"
            >
              <span className="text-2xl">{a.icon}</span>
              <p className="mt-2 text-sm font-semibold text-gray-800">{a.label}</p>
            </button>
          ))}
        </div>
      </section>

      <div className="grid gap-6 lg:grid-cols-2">
        {/* Upcoming events */}
        <section className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
          <div className="mb-3 flex items-center justify-between">
            <h2 className="font-semibold text-gray-800">Upcoming events</h2>
            <Link to="/organizer/events" className="text-sm text-eventura-blue hover:underline">
              View all
            </Link>
          </div>
          {upcoming.length === 0 ? (
            <p className="py-6 text-center text-sm text-gray-500">No upcoming events yet.</p>
          ) : (
            <ul className="divide-y divide-gray-100">
              {upcoming.map((e) => (
                <li key={e.id}>
                  <button
                    onClick={() => navigate(`/organizer/events/${e.id}`)}
                    className="flex w-full items-center justify-between gap-3 py-3 text-left hover:bg-gray-50"
                  >
                    <div className="min-w-0">
                      <p className="truncate text-sm font-medium text-gray-800">{e.title}</p>
                      <p className="truncate text-xs text-gray-500">
                        {e.event_date ?? 'Date not set'}
                        {e.venue_name ? ` · ${e.venue_name}` : ''}
                      </p>
                    </div>
                    <StatusChip status={e.status} />
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>

        {/* Pending booking requests */}
        <section className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
          <div className="mb-3 flex items-center justify-between">
            <h2 className="font-semibold text-gray-800">Awaiting your approval</h2>
            <Link to="/organizer/bookings" className="text-sm text-eventura-blue hover:underline">
              Open queue
            </Link>
          </div>
          {pending.length === 0 ? (
            <p className="py-6 text-center text-sm text-gray-500">Nothing waiting for review.</p>
          ) : (
            <ul className="divide-y divide-gray-100">
              {pending.slice(0, 5).map((b) => (
                <li key={b.id} className="flex items-center justify-between gap-3 py-3">
                  <div className="min-w-0">
                    <p className="truncate text-sm font-medium text-gray-800">
                      {b.package_name ?? b.event_name ?? b.service_name ?? 'Booking request'}
                    </p>
                    <p className="truncate text-xs text-gray-500">
                      {b.customer_name} · {b.event_date ?? 'Date not set'}
                    </p>
                  </div>
                  <div className="flex shrink-0 items-center gap-2">
                    <span className="text-sm font-semibold text-gray-700">{inr(Number(b.estimated_price ?? b.total_amount ?? 0))}</span>
                    <button
                      onClick={() => navigate('/organizer/bookings')}
                      className="rounded-lg bg-eventura-blue px-3 py-1.5 text-xs font-semibold text-white hover:bg-eventura-blue-dark"
                    >
                      Review
                    </button>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </div>
  )
}
