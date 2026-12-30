import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getBookingDetails } from '../../api/bookings'
import { ErrorCard, Spinner, StarRating, StatusChip, inr } from '../../components/ui'
import { submitReview } from '../../api/reviews'
import { useAuth } from '../../context/AuthContext'
import type { Booking } from '../../types/booking'

/**
 * BookingDetailScreen.kt + BookingDetailActivity.kt — details, status timeline,
 * invoice (the app generates an A4 PdfDocument; the web app prints to PDF),
 * review input box ("Share your experience..." placeholder in the app → real submit_review.php).
 */
export default function BookingDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user } = useAuth()
  const [booking, setBooking] = useState<Booking | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [rating, setRating] = useState(5)
  const [comment, setComment] = useState('')
  const [reviewState, setReviewState] = useState<'idle' | 'sending' | 'done' | 'error'>('idle')

  useEffect(() => {
    if (!id) return
    getBookingDetails(Number(id))
      .then(setBooking)
      .catch((e) => setError(e.message ?? 'Failed to load booking'))
  }, [id])

  async function sendReview() {
    if (!booking || !user) return
    setReviewState('sending')
    try {
      await submitReview({
        booking_type: booking.package_id ? 'package' : 'service',
        booking_id: booking.id,
        user_id: user.id,
        vendor_id: booking.vendor_id,
        rating,
        comment,
      })
      setReviewState('done')
      setComment('')
    } catch {
      setReviewState('error')
    }
  }

  if (error) return <ErrorCard message={error} />
  if (!booking) return <Spinner label="Loading booking…" />

  const rows: Array<[string, string | undefined]> = [
    ['Reference', booking.booking_reference],
    ['Package', booking.package_name ?? booking.service_name ?? booking.event_name],
    ['Event type', booking.event_type],
    ['Date', booking.event_date],
    ['Time', booking.event_time],
    ['Venue', booking.venue],
    ['Guests', booking.guest_count != null ? String(booking.guest_count) : undefined],
    ['Organizer / vendor', booking.vendor_name],
    ['Customer', booking.customer_name ?? booking.client_name],
    ['Phone', booking.customer_phone ?? booking.client_phone],
    ['Email', booking.customer_email ?? booking.client_email],
    ['Special requirements', booking.special_requirements],
    ['Admin remarks', booking.admin_remarks],
    ['Rejection reason', booking.rejection_reason],
    ['Created', booking.created_at ? new Date(booking.created_at).toLocaleString() : undefined],
  ]

  return (
    <div className="space-y-6">
      <button onClick={() => navigate(-1)} className="text-sm text-eventura-blue hover:underline">
        ← Back
      </button>

      <div className="flex items-start justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">{booking.package_name ?? booking.event_name ?? 'Booking'}</h1>
          <p className="text-sm text-gray-500">#{booking.booking_reference}</p>
        </div>
        <StatusChip status={booking.status} />
      </div>

      {/* Rejection banner */}
      {(booking.status ?? '').toUpperCase() === 'REJECTED' && booking.rejection_reason && (
        <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          <strong>Rejected:</strong> {booking.rejection_reason}
        </div>
      )}

      {/* Price */}
      <div className="rounded-2xl bg-gradient-to-r from-eventura-blue to-blue-500 p-5 text-white">
        <div className="text-sm opacity-80">{(booking.status ?? '').toUpperCase() === 'PENDING' ? 'Estimated total' : 'Agreed price'}</div>
        <div className="text-3xl font-bold">{inr(booking.modified_price ?? booking.total_amount)}</div>
        {booking.modified_price != null && booking.modified_price !== booking.total_amount && (
          <div className="text-sm opacity-80 line-through">{inr(booking.total_amount)}</div>
        )}
      </div>

      {/* Details */}
      <div className="rounded-2xl border border-gray-100 bg-white p-5 shadow-sm">
        <h2 className="mb-3 font-bold text-gray-800">Booking details</h2>
        <dl className="divide-y divide-gray-50">
          {rows
            .filter(([, v]) => v)
            .map(([k, v]) => (
              <div key={k} className="flex justify-between gap-4 py-2 text-sm">
                <dt className="text-gray-500">{k}</dt>
                <dd className="text-right font-medium text-gray-800">{v}</dd>
              </div>
            ))}
        </dl>
      </div>

      {/* Invoice — the app's Download Invoice (PdfDocument); web = browser print-to-PDF */}
      <button
        onClick={() => window.print()}
        className="w-full rounded-xl border border-eventura-blue py-2.5 font-semibold text-eventura-blue hover:bg-eventura-blue/5"
      >
        🧾 Download Invoice (Print / Save as PDF)
      </button>

      {/* Review box — replaces the app's placeholder "Share your experience..." */}
      <div className="rounded-2xl border border-gray-100 bg-white p-5 shadow-sm">
        <h2 className="mb-3 font-bold text-gray-800">Share your experience</h2>
        {reviewState === 'done' ? (
          <div className="rounded-lg bg-emerald-50 px-4 py-3 text-sm text-emerald-700">
            ✅ Thanks! Your review has been submitted.
          </div>
        ) : (
          <>
            <div className="mb-3">
              <StarRating rating={rating} onChange={setRating} size="text-2xl" />
            </div>
            <textarea
              value={comment}
              onChange={(e) => setComment(e.target.value)}
              rows={3}
              placeholder="Share your experience..."
              className="w-full rounded-lg border border-gray-300 px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
            />
            {reviewState === 'error' && <p className="mt-2 text-sm text-red-600">Failed to submit review. Try again.</p>}
            <button
              onClick={sendReview}
              disabled={reviewState === 'sending' || comment.trim().length === 0}
              className="mt-3 rounded-lg bg-eventura-blue px-5 py-2 text-sm font-semibold text-white hover:bg-eventura-blue-dark disabled:opacity-50"
            >
              {reviewState === 'sending' ? 'Submitting…' : 'Submit Review'}
            </button>
          </>
        )}
      </div>
    </div>
  )
}
