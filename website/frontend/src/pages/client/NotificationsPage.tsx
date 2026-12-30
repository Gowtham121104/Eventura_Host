import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getNotifications, markAllRead, markNotificationRead } from '../../api/notifications'
import { EmptyState, ErrorCard, Spinner } from '../../components/ui'
import { useAuth } from '../../context/AuthContext'
import type { ClientNotification } from '../../types/client'

const FILTERS = ['ALL', 'EVENTS', 'PAYMENTS', 'MESSAGES', 'OFFERS'] as const
type Filter = (typeof FILTERS)[number]

const TYPE_ICONS: Record<string, string> = {
  booking: '📅',
  payment: '💳',
  message: '💬',
  offer: '🎉',
  event: '📅',
  reminder: '⏰',
  new_booking: '📅',
  booking_update: '📅',
  booking_confirmed: '✅',
  booking_rejected: '⛔',
  booking_cancelled: '🛑',
  default: '🔔',
}

/**
 * ClientNotificationsActivity.kt — filter chips (ALL/EVENTS/PAYMENTS/MESSAGES/OFFERS),
 * list with unread highlighting, mark-all-read. Uses the REAL session user id.
 *
 * The filter is applied SERVER-SIDE (get_notifications.php maps each chip to a
 * set of notification types), and every booking notification carries a
 * "View Details" action that opens the full booking record.
 */
export default function NotificationsPage() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [items, setItems] = useState<ClientNotification[]>([])
  const [filter, setFilter] = useState<Filter>('ALL')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  async function load(category: Filter) {
    if (!user) return
    setLoading(true)
    setError(null)
    try {
      const res = await getNotifications({ user_id: user.id, category, per_page: 100 })
      setItems(res.notifications ?? [])
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to load notifications')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load(filter)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, filter])

  async function markRead(n: ClientNotification) {
    if (!user || n.is_read) return
    setItems((prev) => prev.map((x) => (x.id === n.id ? { ...x, is_read: 1 } : x)))
    try {
      await markNotificationRead(n.id, user.id)
    } catch {
      load(filter)
    }
  }

  async function markAll() {
    if (!user) return
    setItems((prev) => prev.map((x) => ({ ...x, is_read: 1 })))
    try {
      await markAllRead(user.id)
    } catch {
      load(filter)
    }
  }

  /** "View Details" — open the booking this notification is about. */
  async function openBooking(n: ClientNotification) {
    const bookingId = n.related_booking_id
    if (bookingId === null || bookingId === undefined || bookingId === '') return
    await markRead(n)
    navigate(`/client/bookings/${bookingId}`)
  }

  const unread = items.filter((n) => !n.is_read).length
  const hasBooking = (n: ClientNotification) =>
    n.related_booking_id !== null && n.related_booking_id !== undefined && n.related_booking_id !== ''

  const stamp = (n: ClientNotification) => n.timestamp ?? n.created_at

  return (
    <div>
      <div className="mb-4 flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-800">
          Notifications {unread > 0 && <span className="text-sm font-medium text-red-500">({unread} unread)</span>}
        </h1>
        {unread > 0 && (
          <button onClick={markAll} className="text-sm font-medium text-eventura-blue hover:underline">
            Mark all read
          </button>
        )}
      </div>

      {/* Filter chips */}
      <div className="mb-5 flex flex-wrap gap-2">
        {FILTERS.map((f) => (
          <button
            key={f}
            onClick={() => setFilter(f)}
            className={`rounded-full px-4 py-1.5 text-sm font-medium transition ${
              filter === f ? 'bg-eventura-blue text-white' : 'border border-gray-200 bg-white text-gray-600'
            }`}
          >
            {f.charAt(0) + f.slice(1).toLowerCase()}
          </button>
        ))}
      </div>

      {loading ? (
        <Spinner label="Loading notifications…" />
      ) : error ? (
        <ErrorCard message={error} onRetry={() => load(filter)} />
      ) : items.length === 0 ? (
        <EmptyState icon="🔔" title="No notifications" subtitle="You're all caught up!" />
      ) : (
        <div className="space-y-2">
          {items.map((n) => (
            <div
              key={n.id}
              onClick={() => markRead(n)}
              className={`flex w-full cursor-pointer items-start gap-3 rounded-xl border p-4 text-left transition ${
                n.is_read
                  ? 'border-gray-100 bg-white'
                  : 'border-eventura-blue/30 bg-eventura-blue/5 hover:border-eventura-blue/50'
              }`}
            >
              <span className="text-xl">{TYPE_ICONS[(n.type ?? '').toLowerCase()] ?? TYPE_ICONS.default}</span>
              <span className="flex-1">
                <span className={`block text-sm ${n.is_read ? 'font-medium text-gray-700' : 'font-bold text-gray-900'}`}>
                  {n.title}
                </span>
                <span className="block text-sm text-gray-500">{n.message}</span>
                <span className="mt-1 block text-xs text-gray-400">
                  {stamp(n) ? new Date(stamp(n)).toLocaleString() : ''}
                </span>
                {hasBooking(n) && (
                  <button
                    onClick={(e) => {
                      e.stopPropagation()
                      openBooking(n)
                    }}
                    className="mt-2 rounded-lg border border-eventura-blue px-3 py-1 text-xs font-medium text-eventura-blue transition hover:bg-eventura-blue hover:text-white"
                  >
                    {n.action_label || 'View Details'}
                  </button>
                )}
              </span>
              {!n.is_read && <span className="mt-1 h-2 w-2 shrink-0 rounded-full bg-eventura-blue" />}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
