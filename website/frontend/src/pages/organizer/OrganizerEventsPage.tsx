import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate, useParams, Link } from 'react-router-dom'
import { createEvent, deleteEvent, getEventDetail, getEvents, updateEvent } from '../../api/organizer'
import { Spinner, ErrorCard, EmptyState, StatusChip } from '../../components/ui'
import type { OrganizerEventRow } from '../../api/organizer'

const CATEGORIES = ['Wedding', 'Birthday', 'Corporate', 'Party', 'Anniversary', 'Graduation']

const field =
  'w-full rounded-lg border border-gray-200 px-3 py-2 text-sm outline-none focus:border-eventura-blue focus:ring-2 focus:ring-eventura-blue/20'
const label = 'mb-1 block text-sm font-medium text-gray-700'

/** OrganizerEventsScreen / EventsListScreen / CreateEventScreen (which the app
 *  never wired up — its FAB is `// TODO: Validate and save to API`). */
export function OrganizerEventsPage() {
  const navigate = useNavigate()
  const [events, setEvents] = useState<OrganizerEventRow[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState<number | null>(null)

  const load = () => {
    setLoading(true)
    setError('')
    getEvents()
      .then(setEvents)
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load events'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  const remove = async (e: OrganizerEventRow) => {
    if (!window.confirm(`Delete "${e.title}"?`)) return
    setBusy(e.id)
    try {
      await deleteEvent(e.id)
      setEvents((prev) => prev.filter((x) => x.id !== e.id))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not delete the event')
    } finally {
      setBusy(null)
    }
  }

  if (loading) return <Spinner label="Loading events…" />
  if (error) return <ErrorCard message={error} onRetry={load} />

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Events</h1>
          <p className="text-sm text-gray-500">{events.length} events on your calendar.</p>
        </div>
        <Link
          to="/organizer/events/new"
          className="rounded-lg bg-eventura-blue px-4 py-2 text-sm font-semibold text-white hover:bg-eventura-blue-dark"
        >
          + New event
        </Link>
      </div>

      {events.length === 0 ? (
        <EmptyState icon="📅" title="No events yet" subtitle="Create your first event to get started." />
      ) : (
        <div className="space-y-3">
          {events.map((e) => (
            <div
              key={e.id}
              className="flex flex-wrap items-center gap-4 rounded-xl border border-gray-100 bg-white p-4 shadow-sm"
            >
              <div className="min-w-0 flex-1">
                <div className="flex items-center gap-2">
                  <button
                    onClick={() => navigate(`/organizer/events/${e.id}`)}
                    className="truncate font-semibold text-gray-800 hover:text-eventura-blue"
                  >
                    {e.title}
                  </button>
                  <StatusChip status={e.status} />
                </div>
                <p className="mt-0.5 text-sm text-gray-500">
                  {[e.event_date, e.category ?? e.event_type, e.venue_name, e.city].filter(Boolean).join(' · ') ||
                    'No details yet'}
                </p>
                {e.client_name && <p className="mt-0.5 text-xs text-gray-400">Client: {e.client_name}</p>}
              </div>
              <div className="flex gap-2">
                <button
                  onClick={() => navigate(`/organizer/events/${e.id}`)}
                  className="rounded-lg border border-gray-200 px-3 py-1.5 text-sm font-medium text-gray-600 hover:bg-gray-50"
                >
                  View
                </button>
                <button
                  onClick={() => navigate(`/organizer/events/${e.id}/edit`)}
                  className="rounded-lg border border-gray-200 px-3 py-1.5 text-sm font-medium text-gray-600 hover:bg-gray-50"
                >
                  Edit
                </button>
                <button
                  onClick={() => remove(e)}
                  disabled={busy === e.id}
                  className="rounded-lg border border-red-200 px-3 py-1.5 text-sm font-medium text-red-600 hover:bg-red-50 disabled:opacity-50"
                >
                  {busy === e.id ? '…' : 'Delete'}
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

/** EventDetailScreen.kt (organizer) — read-only summary with edit/delete. */
export function OrganizerEventDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const eventId = Number(id)
  const [event, setEvent] = useState<OrganizerEventRow | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    getEventDetail(eventId)
      .then(setEvent)
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load the event'))
      .finally(() => setLoading(false))
  }, [eventId])

  if (loading) return <Spinner label="Loading event…" />
  if (error) return <ErrorCard message={error} />
  if (!event) return <EmptyState icon="📅" title="Event not found" />

  const rows: Array<[string, string]> = [
    ['Category', event.category ?? event.event_type ?? '—'],
    ['Date', event.event_date ?? '—'],
    ['Time', [event.start_time, event.end_time].filter(Boolean).join(' – ') || '—'],
    ['Status', event.status ?? '—'],
    ['Venue', event.venue_name ?? '—'],
    ['Address', [event.venue_address, event.city].filter(Boolean).join(', ') || '—'],
    ['Expected guests', event.expected_guests ? String(event.expected_guests) : '—'],
    [
      'Budget',
      event.budget_min || event.budget_max
        ? `₹${Number(event.budget_min ?? 0).toLocaleString('en-IN')} – ₹${Number(event.budget_max ?? 0).toLocaleString('en-IN')}`
        : '—',
    ],
    ['Client', event.client_name ?? '—'],
    ['Client email', event.client_email ?? '—'],
    ['Client phone', event.client_phone ?? '—'],
  ]

  return (
    <div className="mx-auto max-w-3xl space-y-5">
      <button onClick={() => navigate('/organizer/events')} className="text-sm text-eventura-blue hover:underline">
        ← Back to events
      </button>

      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">{event.title}</h1>
          <p className="mt-1 text-sm text-gray-500">{event.description || 'No description provided.'}</p>
        </div>
        <div className="flex gap-2">
          <button
            onClick={() => navigate(`/organizer/events/${event.id}/edit`)}
            className="rounded-lg border border-gray-200 px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
          >
            Edit
          </button>
          <button
            onClick={async () => {
              if (!window.confirm(`Delete "${event.title}"?`)) return
              try {
                await deleteEvent(event.id)
                navigate('/organizer/events')
              } catch (err) {
                setError(err instanceof Error ? err.message : 'Could not delete the event')
              }
            }}
            className="rounded-lg border border-red-200 px-4 py-2 text-sm font-medium text-red-600 hover:bg-red-50"
          >
            Delete
          </button>
        </div>
      </div>

      <div className="rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
        <dl className="grid gap-x-6 gap-y-4 sm:grid-cols-2">
          {rows.map(([k, v]) => (
            <div key={k}>
              <dt className="text-xs font-medium uppercase tracking-wide text-gray-400">{k}</dt>
              <dd className="mt-0.5 text-sm text-gray-800">{v}</dd>
            </div>
          ))}
        </dl>
      </div>
    </div>
  )
}

/** CreateEventScreen.kt + OrganizerEditPackageScreen-style form for events. */
export function OrganizerEventFormPage() {
  const { id } = useParams()
  const eventId = id ? Number(id) : null
  const navigate = useNavigate()

  const [form, setForm] = useState({
    title: '',
    description: '',
    category: CATEGORIES[0],
    event_date: '',
    start_time: '',
    end_time: '',
    venue_name: '',
    venue_address: '',
    city: '',
    expected_guests: '',
    budget_min: '',
    budget_max: '',
    client_name: '',
    client_email: '',
    client_phone: '',
    status: 'upcoming',
  })
  const [loading, setLoading] = useState(!!eventId)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!eventId) return
    getEventDetail(eventId)
      .then((e) =>
        setForm({
          title: e.title ?? '',
          description: e.description ?? '',
          category: e.category ?? e.event_type ?? CATEGORIES[0],
          event_date: e.event_date ?? '',
          start_time: (e.start_time ?? '').slice(0, 5),
          end_time: (e.end_time ?? '').slice(0, 5),
          venue_name: e.venue_name ?? '',
          venue_address: e.venue_address ?? '',
          city: e.city ?? '',
          expected_guests: e.expected_guests ? String(e.expected_guests) : '',
          budget_min: e.budget_min ? String(e.budget_min) : '',
          budget_max: e.budget_max ? String(e.budget_max) : '',
          client_name: e.client_name ?? '',
          client_email: e.client_email ?? '',
          client_phone: e.client_phone ?? '',
          status: e.status ?? 'upcoming',
        }),
      )
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load the event'))
      .finally(() => setLoading(false))
  }, [eventId])

  const set = (k: keyof typeof form) => (e: { target: { value: string } }) =>
    setForm((f) => ({ ...f, [k]: e.target.value }))

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    if (!form.title.trim()) return setError('Enter an event title.')
    if (!form.category) return setError('Choose a category.')
    if (!form.event_date) return setError('Pick an event date.')

    setSaving(true)
    try {
      const payload: Record<string, unknown> = {
        ...form,
        expected_guests: form.expected_guests ? Number(form.expected_guests) : null,
        budget_min: form.budget_min ? Number(form.budget_min) : null,
        budget_max: form.budget_max ? Number(form.budget_max) : null,
        event_type: form.category,
      }
      if (eventId) await updateEvent({ event_id: eventId, ...payload })
      else await createEvent(payload)
      navigate('/organizer/events')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not save the event')
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <Spinner label="Loading event…" />

  return (
    <div className="mx-auto max-w-2xl">
      <button onClick={() => navigate('/organizer/events')} className="mb-4 text-sm text-eventura-blue hover:underline">
        ← Back to events
      </button>
      <h1 className="text-2xl font-bold text-gray-900">{eventId ? 'Edit event' : 'New event'}</h1>

      <form onSubmit={submit} className="mt-6 space-y-4 rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">{error}</div>
        )}

        <div>
          <label className={label} htmlFor="ev-title">
            Event title
          </label>
          <input id="ev-title" className={field} value={form.title} onChange={set('title')} required />
        </div>

        <div>
          <label className={label} htmlFor="ev-desc">
            Description
          </label>
          <textarea id="ev-desc" rows={3} className={field} value={form.description} onChange={set('description')} />
        </div>

        <div className="grid gap-4 sm:grid-cols-3">
          <div>
            <label className={label} htmlFor="ev-cat">
              Category
            </label>
            <select id="ev-cat" className={field} value={form.category} onChange={set('category')}>
              {CATEGORIES.map((c) => (
                <option key={c}>{c}</option>
              ))}
            </select>
          </div>
          <div>
            <label className={label} htmlFor="ev-date">
              Date
            </label>
            <input id="ev-date" type="date" className={field} value={form.event_date} onChange={set('event_date')} required />
          </div>
          <div>
            <label className={label} htmlFor="ev-status">
              Status
            </label>
            <select id="ev-status" className={field} value={form.status} onChange={set('status')}>
              <option value="upcoming">Upcoming</option>
              <option value="completed">Completed</option>
              <option value="cancelled">Cancelled</option>
            </select>
          </div>
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className={label} htmlFor="ev-start">
              Start time
            </label>
            <input id="ev-start" type="time" className={field} value={form.start_time} onChange={set('start_time')} />
          </div>
          <div>
            <label className={label} htmlFor="ev-end">
              End time
            </label>
            <input id="ev-end" type="time" className={field} value={form.end_time} onChange={set('end_time')} />
          </div>
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className={label} htmlFor="ev-venue">
              Venue
            </label>
            <input id="ev-venue" className={field} value={form.venue_name} onChange={set('venue_name')} />
          </div>
          <div>
            <label className={label} htmlFor="ev-city">
              City
            </label>
            <input id="ev-city" className={field} value={form.city} onChange={set('city')} />
          </div>
        </div>

        <div>
          <label className={label} htmlFor="ev-addr">
            Venue address
          </label>
          <input id="ev-addr" className={field} value={form.venue_address} onChange={set('venue_address')} />
        </div>

        <div className="grid gap-4 sm:grid-cols-3">
          <div>
            <label className={label} htmlFor="ev-guests">
              Expected guests
            </label>
            <input
              id="ev-guests"
              type="number"
              min={0}
              className={field}
              value={form.expected_guests}
              onChange={set('expected_guests')}
            />
          </div>
          <div>
            <label className={label} htmlFor="ev-bmin">
              Budget from (₹)
            </label>
            <input
              id="ev-bmin"
              type="number"
              min={0}
              className={field}
              value={form.budget_min}
              onChange={set('budget_min')}
            />
          </div>
          <div>
            <label className={label} htmlFor="ev-bmax">
              Budget to (₹)
            </label>
            <input
              id="ev-bmax"
              type="number"
              min={0}
              className={field}
              value={form.budget_max}
              onChange={set('budget_max')}
            />
          </div>
        </div>

        <fieldset className="space-y-3 border-t border-gray-100 pt-4">
          <legend className="text-sm font-semibold text-gray-700">Client</legend>
          <div className="grid gap-4 sm:grid-cols-3">
            <div>
              <label className={label} htmlFor="ev-cname">
                Name
              </label>
              <input id="ev-cname" className={field} value={form.client_name} onChange={set('client_name')} />
            </div>
            <div>
              <label className={label} htmlFor="ev-cemail">
                Email
              </label>
              <input
                id="ev-cemail"
                type="email"
                className={field}
                value={form.client_email}
                onChange={set('client_email')}
              />
            </div>
            <div>
              <label className={label} htmlFor="ev-cphone">
                Phone
              </label>
              <input id="ev-cphone" className={field} value={form.client_phone} onChange={set('client_phone')} />
            </div>
          </div>
        </fieldset>

        <div className="flex gap-3 pt-2">
          <button
            type="submit"
            disabled={saving}
            className="flex-1 rounded-lg bg-eventura-blue py-2.5 text-sm font-semibold text-white hover:bg-eventura-blue-dark disabled:opacity-60"
          >
            {saving ? 'Saving…' : eventId ? 'Save changes' : 'Create event'}
          </button>
          <button
            type="button"
            onClick={() => navigate('/organizer/events')}
            className="rounded-lg border border-gray-200 px-5 py-2.5 text-sm font-medium text-gray-600 hover:bg-gray-50"
          >
            Cancel
          </button>
        </div>
      </form>
    </div>
  )
}
