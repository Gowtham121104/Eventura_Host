import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { cancelBooking, getClientBookings } from '../../api/bookings'
import { EmptyState, ErrorCard, Spinner, StatusChip, inr } from '../../components/ui'
import type { Booking, BookingStatus } from '../../types/booking'
import { useAuth } from '../../context/AuthContext'

const TABS: Array<{ label: string; status?: BookingStatus }> = [
  { label: 'All' },
  { label: 'Pending', status: 'PENDING' },
  { label: 'Confirmed', status: 'CONFIRMED' },
  { label: 'Completed', status: 'COMPLETED' },
]

/**
 * MyEventsScreen.kt — status tabs (All/Pending/Confirmed/Completed), booking rows → detail, cancel action.
 */
export default function BookingsPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const { user } = useAuth()
  const [tab, setTab] = useState(0)
  const [bookings, setBookings] = useState<Booking[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const justBooked = (location.state as { justBooked?: boolean } | null)?.justBooked

  async function load() {
    setLoading(true)
    setError(null)
    try {
      const res = await getClientBookings({ client_id: user?.id, per_page: 100 })
      setBookings(res.data ?? [])
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to load bookings')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const activeStatus = TABS[tab].status
  // Writers use 'PENDING' but create_package_booking.php inserts 'pending' — compare case-insensitively
  const visible = activeStatus
    ? bookings.filter((b) => (b.status ?? '').toUpperCase() === activeStatus)
    : bookings

  async function onCancel(b: Booking) {
    if (!user) return
    if (!confirm(`Cancel booking ${b.booking_reference}?`)) return
    try {
      await cancelBooking(b.id, user.id)
      await load()
    } catch (e) {
      alert(e instanceof Error ? e.message : 'Cancel failed')
    }
  }

  return (
    <div>
      <h1 className="mb-4 text-2xl font-bold text-gray-800">My Events</h1>

      {justBooked && (
        <div className="mb-4 rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800">
          ✅ Booking submitted! The organizer will review it shortly.
        </div>
      )}

      {/* Status tabs */}
      <div className="mb-5 flex gap-2 overflow-x-auto">
        {TABS.map((t, i) => (
          <button
            key={t.label}
            onClick={() => setTab(i)}
            className={`rounded-full px-4 py-1.5 text-sm font-medium transition ${
              tab === i ? 'bg-eventura-blue text-white' : 'border border-gray-200 bg-white text-gray-600'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {loading ? (
        <Spinner label="Loading bookings…" />
      ) : error ? (
        <ErrorCard message={error} onRetry={load} />
      ) : visible.length === 0 ? (
        <EmptyState icon="📅" title="No bookings" subtitle="Book a package and it will show up here" />
      ) : (
        <div className="space-y-3">
          {visible.map((b) => (
            <div
              key={b.id}
              role="button"
              tabIndex={0}
              onKeyDown={(e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                  e.preventDefault()
                  navigate(`/client/bookings/${b.id}`)
                }
              }}
              className="cursor-pointer rounded-xl border border-gray-100 bg-white p-4 shadow-sm transition hover:border-eventura-blue/40 hover:shadow"
              onClick={() => navigate(`/client/bookings/${b.id}`)}
            >
              <div className="flex items-start justify-between gap-3">
                <div>
                  <div className="font-semibold text-gray-800">{b.package_name ?? b.event_name ?? 'Booking'}</div>
                  <div className="text-sm text-gray-500">
                    {b.event_date ? new Date(b.event_date).toLocaleDateString() : ''}
                    {b.venue ? ` · ${b.venue}` : ''}
                  </div>
                  <div className="mt-1 text-xs text-gray-400">#{b.booking_reference}</div>
                </div>
                <div className="flex flex-col items-end gap-1">
                  <StatusChip status={b.status} />
                  {/* create_package_booking.php only sets estimated_price; total_amount stays 0 */}
                  <span className="font-bold text-gray-800">
                    {inr(b.modified_price ?? (Number(b.total_amount) > 0 ? b.total_amount : b.estimated_price))}
                  </span>
                </div>
              </div>
              {['PENDING', 'CONFIRMED'].includes((b.status ?? '').toUpperCase()) && (
                <div className="mt-3 flex justify-end border-t border-gray-50 pt-2">
                  <button
                    onClick={(e) => {
                      e.stopPropagation()
                      onCancel(b)
                    }}
                    className="text-sm font-medium text-red-600 hover:underline"
                  >
                    Cancel booking
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
