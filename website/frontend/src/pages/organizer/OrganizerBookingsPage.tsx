import { useEffect, useState } from 'react'
import { getPendingBookings, updateBookingStatus } from '../../api/organizer'
import { Spinner, ErrorCard, EmptyState, inr, StatusChip } from '../../components/ui'
import type { Booking } from '../../types/booking'

/** RejectionDialog.kt ships eight preset reasons plus a free-text option. */
const REJECTION_REASONS = [
  'Date not available',
  'Venue not available',
  'Budget does not match',
  'Guest count exceeds capacity',
  'Package no longer offered',
  'Incomplete booking details',
  'Unable to contact the client',
  'Other',
]

const field =
  'w-full rounded-lg border border-gray-200 px-3 py-2 text-sm outline-none focus:border-eventura-blue focus:ring-2 focus:ring-eventura-blue/20'
const label = 'mb-1 block text-sm font-medium text-gray-700'

type Dialog =
  | { kind: 'approve'; booking: Booking }
  | { kind: 'reject'; booking: Booking }
  | null

/**
 * BookingRequestsScreen.kt + ApprovalDialog.kt + RejectionDialog.kt.
 * The backend only allows actioning a booking while it is PENDING and expects
 * `action` (APPROVE/REJECT) rather than a status field.
 */
export default function OrganizerBookingsPage() {
  const [bookings, setBookings] = useState<Booking[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [dialog, setDialog] = useState<Dialog>(null)

  const load = () => {
    setLoading(true)
    setError('')
    getPendingBookings()
      .then(setBookings)
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load bookings'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  const decide = async (
    booking: Booking,
    action: 'APPROVE' | 'REJECT',
    extra: { remarks?: string; modified_price?: number; rejection_reason?: string },
  ) => {
    try {
      await updateBookingStatus({ booking_id: booking.id, action, ...extra })
      setBookings((prev) => prev.filter((b) => b.id !== booking.id))
      setDialog(null)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not update the booking')
      setDialog(null)
    }
  }

  if (loading) return <Spinner label="Loading requests…" />
  if (error) return <ErrorCard message={error} onRetry={load} />

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Booking requests</h1>
        <p className="text-sm text-gray-500">
          {bookings.length === 0 ? 'Nothing waiting for review.' : `${bookings.length} awaiting your decision.`}
        </p>
      </div>

      {bookings.length === 0 ? (
        <EmptyState icon="✅" title="All caught up" subtitle="New booking requests will appear here." />
      ) : (
        <div className="space-y-3">
          {bookings.map((b) => (
            <div key={b.id} className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div className="min-w-0">
                  <div className="flex items-center gap-2">
                    <h3 className="font-semibold text-gray-800">
                      {b.package_name ?? b.event_name ?? b.service_name ?? 'Booking request'}
                    </h3>
                    <StatusChip status={b.status} />
                  </div>
                  <p className="mt-1 text-sm text-gray-500">
                    {b.customer_name} · {b.customer_email}
                  </p>
                  <p className="mt-1 text-sm text-gray-500">
                    {[b.event_date, b.venue, b.guest_count ? `${b.guest_count} guests` : null]
                      .filter(Boolean)
                      .join(' · ') || 'Details not provided'}
                  </p>
                  {b.special_requirements && (
                    <p className="mt-2 rounded-lg bg-gray-50 px-3 py-2 text-sm text-gray-600">
                      {b.special_requirements}
                    </p>
                  )}
                  <p className="mt-2 text-xs text-gray-400">
                    Reference {b.booking_reference} · requested {b.created_at?.slice(0, 10)}
                  </p>
                </div>
                <div className="text-right">
                  <p className="text-lg font-bold text-gray-800">
                    {inr(Number(b.modified_price ?? b.estimated_price ?? b.total_amount ?? 0))}
                  </p>
                  {b.modified_price != null && (
                    <p className="text-xs text-gray-400">revised from {inr(Number(b.estimated_price ?? 0))}</p>
                  )}
                </div>
              </div>

              <div className="mt-4 flex gap-3 border-t border-gray-100 pt-4">
                <button
                  onClick={() => setDialog({ kind: 'approve', booking: b })}
                  className="flex-1 rounded-lg bg-emerald-600 py-2 text-sm font-semibold text-white hover:bg-emerald-700"
                >
                  Approve
                </button>
                <button
                  onClick={() => setDialog({ kind: 'reject', booking: b })}
                  className="flex-1 rounded-lg border border-red-200 py-2 text-sm font-semibold text-red-600 hover:bg-red-50"
                >
                  Reject
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {dialog?.kind === 'approve' && (
        <ApproveDialog
          booking={dialog.booking}
          onClose={() => setDialog(null)}
          onConfirm={(remarks, modified) =>
            decide(dialog.booking, 'APPROVE', {
              remarks: remarks || undefined,
              modified_price: modified || undefined,
            })
          }
        />
      )}

      {dialog?.kind === 'reject' && (
        <RejectDialog
          booking={dialog.booking}
          onClose={() => setDialog(null)}
          onConfirm={(reason, remarks) =>
            decide(dialog.booking, 'REJECT', {
              rejection_reason: reason,
              remarks: remarks || undefined,
            })
          }
        />
      )}
    </div>
  )
}

function Modal({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
      <div className="max-h-[90vh] w-full max-w-md overflow-y-auto rounded-xl bg-white p-6 shadow-xl">
        <h2 className="text-lg font-bold text-gray-900">{title}</h2>
        <div className="mt-4">{children}</div>
      </div>
    </div>
  )
}

/** ApprovalDialog.kt — optional remarks + optional revised price. */
function ApproveDialog({
  booking,
  onClose,
  onConfirm,
}: {
  booking: Booking
  onClose: () => void
  onConfirm: (remarks: string, modified: number) => void
}) {
  const [remarks, setRemarks] = useState('')
  const [modified, setModified] = useState('')

  return (
    <Modal title="Approve booking">
      <p className="text-sm text-gray-500">
        {booking.package_name ?? booking.event_name ?? 'Booking'} for {booking.customer_name}
      </p>
      <div className="mt-4 space-y-3">
        <div>
          <label className={label} htmlFor="ap-remarks">
            Remarks <span className="font-normal text-gray-400">(optional)</span>
          </label>
          <textarea
            id="ap-remarks"
            rows={3}
            className={field}
            value={remarks}
            onChange={(e) => setRemarks(e.target.value)}
            placeholder="Anything the client should know"
          />
        </div>
        <div>
          <label className={label} htmlFor="ap-price">
            Revised price (₹) <span className="font-normal text-gray-400">(optional)</span>
          </label>
          <input
            id="ap-price"
            type="number"
            min={0}
            className={field}
            value={modified}
            onChange={(e) => setModified(e.target.value)}
            placeholder={String(Number(booking.estimated_price ?? booking.total_amount ?? 0))}
          />
        </div>
      </div>
      <div className="mt-5 flex gap-3">
        <button
          onClick={() => onConfirm(remarks, Number(modified || 0))}
          className="flex-1 rounded-lg bg-emerald-600 py-2 text-sm font-semibold text-white hover:bg-emerald-700"
        >
          Confirm approval
        </button>
        <button
          onClick={onClose}
          className="rounded-lg border border-gray-200 px-5 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
        >
          Cancel
        </button>
      </div>
    </Modal>
  )
}

/** RejectionDialog.kt — preset reason chips plus a custom entry. */
function RejectDialog({
  booking,
  onClose,
  onConfirm,
}: {
  booking: Booking
  onClose: () => void
  onConfirm: (reason: string, remarks: string) => void
}) {
  const [reason, setReason] = useState(REJECTION_REASONS[0])
  const [custom, setCustom] = useState('')
  const [remarks, setRemarks] = useState('')

  const finalReason = reason === 'Other' ? custom.trim() || 'Other' : reason

  return (
    <Modal title="Reject booking">
      <p className="text-sm text-gray-500">
        {booking.package_name ?? booking.event_name ?? 'Booking'} for {booking.customer_name}
      </p>
      <div className="mt-4 space-y-3">
        <div>
          <span className={label}>Reason</span>
          <div className="flex flex-wrap gap-2">
            {REJECTION_REASONS.map((r) => (
              <button
                key={r}
                onClick={() => setReason(r)}
                className={`rounded-full px-3 py-1.5 text-xs font-medium transition ${
                  reason === r ? 'bg-red-600 text-white' : 'border border-gray-200 text-gray-600 hover:bg-gray-50'
                }`}
              >
                {r}
              </button>
            ))}
          </div>
        </div>
        {reason === 'Other' && (
          <div>
            <label className={label} htmlFor="rj-custom">
              Specify the reason
            </label>
            <input
              id="rj-custom"
              className={field}
              value={custom}
              onChange={(e) => setCustom(e.target.value)}
              required
            />
          </div>
        )}
        <div>
          <label className={label} htmlFor="rj-remarks">
            Remarks <span className="font-normal text-gray-400">(optional)</span>
          </label>
          <textarea
            id="rj-remarks"
            rows={3}
            className={field}
            value={remarks}
            onChange={(e) => setRemarks(e.target.value)}
          />
        </div>
      </div>
      <div className="mt-5 flex gap-3">
        <button
          onClick={() => onConfirm(finalReason, remarks)}
          disabled={reason === 'Other' && !custom.trim()}
          className="flex-1 rounded-lg bg-red-600 py-2 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-50"
        >
          Reject booking
        </button>
        <button
          onClick={onClose}
          className="rounded-lg border border-gray-200 px-5 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
        >
          Cancel
        </button>
      </div>
    </Modal>
  )
}
