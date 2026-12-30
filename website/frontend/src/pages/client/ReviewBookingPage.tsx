import { useEffect, useState } from 'react'
import { useLocation, useNavigate, useParams } from 'react-router-dom'
import { getPackageById } from '../../api/packages'
import { createPackageBooking, getVenues } from '../../api/bookings'
import { getProfile } from '../../api/profile'
import { ErrorCard, Spinner, inr } from '../../components/ui'
import type { Venue } from '../../types/booking'
import { useAuth } from '../../context/AuthContext'

/**
 * organizer_profiles.business_name for the platform organizer (user_id 3).
 * create_package_booking.php 400s without vendor fields, but `packages` has no
 * vendor_id column and no client endpoint exposes the organizer profile — so we
 * use the real seeded value rather than the app's placeholder Gson default.
 */
const DEFAULT_VENDOR_ID = 1
const DEFAULT_VENDOR_NAME = 'Elegant Events Co.'

/**
 * ReviewBookingScreen.kt (1166 lines) — venue picker (loadVenues), guest count,
 * price summary, payment terms card (50% advance / 25% after event),
 * submit → PackageBookingViewModel.submitPackageBookingFromReview → popBackStack("dashboard").
 */
export default function ReviewBookingPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const location = useLocation()
  const { user } = useAuth()

  const passed = location.state as { selectedInclusions?: string[]; totalPrice?: number } | null

  const [pkgName, setPkgName] = useState('')
  const [pkgPrice, setPkgPrice] = useState(0)
  const [venues, setVenues] = useState<Venue[]>([])
  const [venueId, setVenueId] = useState<number | null>(null)
  const [venueName, setVenueName] = useState('')
  const [guests, setGuests] = useState('')
  const [eventDate, setEventDate] = useState('')
  const [eventTime, setEventTime] = useState('')
  const [requirements, setRequirements] = useState('')
  const [phone, setPhone] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const selectedInclusions = passed?.selectedInclusions ?? []
  const total = passed?.totalPrice ?? pkgPrice

  useEffect(() => {
    if (!id) return
    Promise.all([
      getPackageById(Number(id)),
      getVenues().catch(() => [] as Venue[]),
      getProfile().catch(() => null),
    ])
      .then(([p, v, prof]) => {
        setPkgName(p.name)
        setPkgPrice(p.price)
        setVenues(v)
        setPhone(prof?.phone ?? user?.phone ?? '')
      })
      .catch((e) => setError(e.message ?? 'Failed to load'))
      .finally(() => setLoading(false))
  }, [id])

  async function submit() {
    if (!user || !id) return
    setError(null)
    // create_package_booking.php rejects on any missing required field (400)
    const venue = venues.find((v) => v.id === venueId)
    const venueText = venue?.name ?? venueName
    if (!venueText) return setError('Please pick or enter a venue')
    if (!eventDate) return setError('Please choose an event date')
    if (!eventTime) return setError('Please choose an event time')
    if (!guests || Number(guests) < 1) return setError('Please enter the number of guests')
    if (!phone) return setError('Add a phone number to your profile before booking (Profile → Edit)')
    setSubmitting(true)
    try {
      await createPackageBooking({
        user_id: user.id,
        client_id: user.id,
        // The API requires vendor fields but the packages table has no vendor_id,
        // and no client endpoint exposes the organizer's business name — so we send
        // the platform organizer's real profile value instead of the app's placeholder.
        vendor_id: DEFAULT_VENDOR_ID,
        vendor_name: DEFAULT_VENDOR_NAME,
        package_id: Number(id),
        package_name: pkgName,
        event_type: 'Package',
        event_name: `${pkgName} booking`,
        event_date: eventDate,
        event_time: eventTime,
        venue: venueText,
        venue_name: venue?.name,
        venue_address: venue?.address,
        venue_city: venue?.city,
        guest_count: Number(guests),
        number_of_guests: Number(guests),
        customer_name: user.name,
        customer_phone: phone,
        customer_email: user.email,
        preferred_contact_method: 'phone',
        special_requirements: requirements || undefined,
        estimated_price: total,
      })
      // Success → the app pops back to dashboard; we go to My Bookings to see the new PENDING booking
      navigate('/client/bookings', { replace: true, state: { justBooked: true } })
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Booking failed')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <Spinner label="Preparing your booking…" />
  if (error && !pkgName) return <ErrorCard message={error} />

  const advance = Math.round(total * 0.5)

  return (
    <div className="space-y-6">
      <button onClick={() => navigate(-1)} className="text-sm text-eventura-blue hover:underline">
        ← Back
      </button>

      <h1 className="text-2xl font-bold text-gray-800">Review & Confirm</h1>

      {error && <div className="rounded-lg bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-700">{error}</div>}

      {/* Package summary */}
      <div className="rounded-2xl border border-gray-100 bg-white p-5 shadow-sm">
        <div className="flex items-center justify-between">
          <h2 className="font-bold text-gray-800">{pkgName}</h2>
          <span className="text-lg font-bold text-eventura-blue">{inr(total)}</span>
        </div>
        {selectedInclusions.length > 0 && (
          <ul className="mt-3 space-y-1 text-sm text-gray-600">
            {selectedInclusions.map((s) => (
              <li key={s} className="flex gap-2">
                <span className="text-emerald-500">✓</span> {s}
              </li>
            ))}
          </ul>
        )}
      </div>

      {/* Venue picker — mirrors loadVenues() in the app */}
      <div className="rounded-2xl border border-gray-100 bg-white p-5 shadow-sm">
        <h2 className="mb-3 font-bold text-gray-800">Venue</h2>
        {venues.length > 0 ? (
          <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
            {venues.map((v) => (
              <button
                key={v.id}
                onClick={() => {
                  setVenueId(v.id)
                  setVenueName(v.name)
                }}
                className={`rounded-xl border-2 p-3 text-left transition ${
                  venueId === v.id ? 'border-eventura-blue bg-eventura-blue/5' : 'border-gray-200 hover:border-gray-300'
                }`}
              >
                <div className="font-semibold text-gray-800">{v.name}</div>
                <div className="text-sm text-gray-500">{v.city}</div>
                <div className="mt-1 text-sm font-semibold text-eventura-blue">{inr(v.amount)}</div>
              </button>
            ))}
          </div>
        ) : (
          <input
            value={venueName}
            onChange={(e) => {
              setVenueName(e.target.value)
              setVenueId(null)
            }}
            placeholder="Enter venue name / location"
            className="w-full rounded-lg border border-gray-300 px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
          />
        )}
      </div>

      {/* Event details */}
      <div className="grid grid-cols-1 gap-4 rounded-2xl border border-gray-100 bg-white p-5 shadow-sm sm:grid-cols-3">
        <div>
          <label className="mb-1 block text-sm font-medium text-gray-700">Event date</label>
          <input
            type="date"
            value={eventDate}
            onChange={(e) => setEventDate(e.target.value)}
            className="w-full rounded-lg border border-gray-300 px-3 py-2.5 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
          />
        </div>
        <div>
          <label className="mb-1 block text-sm font-medium text-gray-700">Event time</label>
          <input
            type="time"
            value={eventTime}
            onChange={(e) => setEventTime(e.target.value)}
            className="w-full rounded-lg border border-gray-300 px-3 py-2.5 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
          />
        </div>
        <div>
          <label className="mb-1 block text-sm font-medium text-gray-700">Guests</label>
          <input
            type="number"
            min={1}
            value={guests}
            onChange={(e) => setGuests(e.target.value)}
            className="w-full rounded-lg border border-gray-300 px-3 py-2.5 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
          />
        </div>
      </div>

      {/* Special requirements */}
      <div className="rounded-2xl border border-gray-100 bg-white p-5 shadow-sm">
        <label className="mb-1 block font-bold text-gray-800">Special requirements</label>
        <textarea
          value={requirements}
          onChange={(e) => setRequirements(e.target.value)}
          rows={3}
          placeholder="Any special requests for the organizer…"
          className="w-full rounded-lg border border-gray-300 px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
        />
      </div>

      {/* Payment terms — the app's payment-terms card (50% advance / 25% after event) */}
      <div className="rounded-2xl border border-blue-100 bg-blue-50 p-5">
        <h3 className="font-bold text-blue-900">Payment terms</h3>
        <ul className="mt-2 space-y-1 text-sm text-blue-800">
          <li>• 50% advance ({inr(advance)}) to confirm the booking</li>
          <li>• 25% after the event</li>
          <li>• 25% on the event day</li>
        </ul>
        <div className="mt-3 flex justify-between border-t border-blue-200 pt-3 font-bold text-blue-900">
          <span>Total</span>
          <span>{inr(total)}</span>
        </div>
      </div>

      {/* Confirm */}
      <button
        onClick={submit}
        disabled={submitting}
        className="w-full rounded-xl bg-eventura-blue py-3.5 font-semibold text-white transition hover:bg-eventura-blue-dark disabled:opacity-50"
      >
        {submitting ? 'Confirming booking…' : `Confirm Booking — ${inr(total)}`}
      </button>
      <p className="text-center text-xs text-gray-400">
        Your booking will be sent to the organizer for approval.
      </p>
    </div>
  )
}
