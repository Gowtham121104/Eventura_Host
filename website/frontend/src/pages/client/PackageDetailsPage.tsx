import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getPackageById } from '../../api/packages'
import { ErrorCard, Spinner, StarRating, inr } from '../../components/ui'
import { resolveImageUrl } from '../../config/api'
import type { OrganizerPackage } from '../../types/organizer'

/**
 * PackageDetailsScreen.kt (1239 lines) — gallery, info, inclusions, reviews placeholder,
 * Book Now → review booking, Customize → customize, Contact Organizer (TODO in app → dialog here).
 */
export default function PackageDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [pkg, setPkg] = useState<OrganizerPackage | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [imgIdx, setImgIdx] = useState(0)
  const [showContact, setShowContact] = useState(false)

  useEffect(() => {
    if (!id) return
    getPackageById(Number(id))
      .then(setPkg)
      .catch((e) => setError(e.message ?? 'Failed to load package'))
  }, [id])

  if (error) return <ErrorCard message={error} />
  if (!pkg) return <Spinner label="Loading package…" />

  const images = (pkg.images?.length ? pkg.images : pkg.image ? [pkg.image] : []) as string[]
  const price = pkg.price

  return (
    <div className="space-y-6">
      {/* Back */}
      <button onClick={() => navigate(-1)} className="text-sm text-eventura-blue hover:underline">
        ← Back
      </button>

      {/* Gallery */}
      <div className="overflow-hidden rounded-2xl bg-gradient-to-br from-blue-100 to-eventura-blue/20">
        {images.length > 0 && (
          <img src={resolveImageUrl(images[imgIdx])} alt={pkg.name} className="h-64 w-full object-cover sm:h-80" />
        )}
      </div>
      {images.length > 1 && (
        <div className="flex gap-2 overflow-x-auto">
          {images.map((img, i) => (
            <button
              key={i}
              onClick={() => setImgIdx(i)}
              className={`h-14 w-20 shrink-0 overflow-hidden rounded-lg border-2 ${i === imgIdx ? 'border-eventura-blue' : 'border-transparent'}`}
            >
              <img src={resolveImageUrl(img)} alt="" className="h-full w-full object-cover" />
            </button>
          ))}
        </div>
      )}

      {/* Header */}
      <div>
        <div className="flex flex-wrap items-center gap-2">
          <span className="rounded-full bg-eventura-blue/10 px-3 py-1 text-xs font-semibold text-eventura-blue">
            {pkg.event_type ?? pkg.category ?? 'Package'}
          </span>
          {pkg.status && <span className="text-xs text-gray-400">{pkg.status}</span>}
        </div>
        <h1 className="mt-2 text-3xl font-bold text-gray-800">{pkg.name}</h1>
        <div className="mt-2 flex items-center gap-3 text-sm text-gray-500">
          <StarRating rating={pkg.rating ?? 0} />
          <span>({pkg.review_count ?? 0} reviews)</span>
        </div>
        {pkg.description && <p className="mt-3 leading-relaxed text-gray-600">{pkg.description}</p>}
      </div>

      {/* Facts grid */}
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
        {([
          pkg.max_guests != null ? { label: 'Max guests', value: String(pkg.max_guests) } : null,
          pkg.duration ? { label: 'Duration', value: pkg.duration } : null,
          pkg.venue ? { label: 'Venue', value: pkg.venue } : null,
          { label: 'Base price', value: inr(price) },
        ] as Array<{ label: string; value: string } | null>)
          .filter((f): f is { label: string; value: string } => f !== null)
          .map((f) => (
            <div key={f.label} className="rounded-xl border border-gray-100 bg-white p-3 text-center shadow-sm">
              <div className="text-xs text-gray-500">{f.label}</div>
              <div className="mt-1 font-semibold text-gray-800">{f.value}</div>
            </div>
          ))}
      </div>

      {/* Inclusions */}
      {pkg.inclusions && pkg.inclusions.length > 0 && (
        <section>
          <h2 className="mb-2 text-lg font-bold text-gray-800">What&apos;s included</h2>
          <ul className="space-y-2">
            {pkg.inclusions.map((inc, i) => (
              <li key={i} className="flex items-start gap-2 rounded-lg bg-white p-3 shadow-sm">
                <span className="text-emerald-500">✓</span>
                <span>
                  <span className="font-medium text-gray-800">{inc.service_name}</span>
                  {inc.description && <span className="block text-sm text-gray-500">{inc.description}</span>}
                </span>
              </li>
            ))}
          </ul>
        </section>
      )}

      {/* Reviews — the app shows a placeholder here; we show the same static note until Phase 4 listing endpoint */}
      <section>
        <h2 className="mb-2 text-lg font-bold text-gray-800">Reviews</h2>
        <div className="rounded-xl bg-white p-4 text-sm text-gray-500 shadow-sm">
          No reviews yet. Reviews appear here after your event is completed.
        </div>
      </section>

      {/* Sticky action bar */}
      <div className="sticky bottom-20 flex gap-3 rounded-2xl border border-gray-100 bg-white p-4 shadow-lg">
        <div className="flex-1">
          <div className="text-xs text-gray-500">Starting at</div>
          <div className="text-xl font-bold text-eventura-blue">{inr(price)}</div>
        </div>
        <button
          onClick={() => setShowContact(true)}
          className="rounded-xl border border-eventura-blue px-4 py-2.5 text-sm font-semibold text-eventura-blue hover:bg-eventura-blue/5"
        >
          Contact
        </button>
        <button
          onClick={() => navigate(`/client/packages/${pkg.id}/customize`)}
          className="rounded-xl border border-gray-300 px-4 py-2.5 text-sm font-semibold text-gray-700 hover:bg-gray-50"
        >
          Customize
        </button>
        <button
          onClick={() => navigate(`/client/packages/${pkg.id}/review`)}
          className="flex-1 rounded-xl bg-eventura-blue px-6 py-2.5 font-semibold text-white hover:bg-eventura-blue-dark"
        >
          Book Now
        </button>
      </div>

      {/* Contact dialog — fills the app's `// TODO: Open contact dialog` */}
      {showContact && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 px-4" onClick={() => setShowContact(false)}>
          <div className="w-full max-w-sm rounded-2xl bg-white p-6" onClick={(e) => e.stopPropagation()}>
            <h3 className="text-lg font-bold text-gray-800">Contact Organizer</h3>
            <p className="mt-2 text-sm text-gray-600">
              Reach out to the organizer about <span className="font-semibold">{pkg.name}</span> — they&apos;ll respond
              through your Eventura notifications.
            </p>
            <div className="mt-4 flex justify-end gap-2">
              <button onClick={() => setShowContact(false)} className="rounded-lg px-4 py-2 text-sm text-gray-600 hover:bg-gray-100">
                Close
              </button>
              <button
                onClick={() => {
                  setShowContact(false)
                  navigate('/client/bookings')
                }}
                className="rounded-lg bg-eventura-blue px-4 py-2 text-sm font-semibold text-white hover:bg-eventura-blue-dark"
              >
                My bookings
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
