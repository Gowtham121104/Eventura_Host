import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { createPackage, getPackageDetail, updatePackage } from '../../api/organizer'
import { Spinner } from '../../components/ui'
import type { OrganizerPackage } from '../../types/organizer'

const EVENT_TYPES = ['Wedding', 'Birthday', 'Corporate', 'Party', 'Anniversary', 'Graduation']

const field =
  'w-full rounded-lg border border-gray-200 px-3 py-2 text-sm outline-none focus:border-eventura-blue focus:ring-2 focus:ring-eventura-blue/20'
const label = 'mb-1 block text-sm font-medium text-gray-700'

/**
 * Combined create/edit form — stands in for CreateEventScreen.kt (whose FAB is
 * `// TODO: Validate and save to API`) and OrganizerEditPackageScreen.kt.
 * update_package.php requires status + image on every call, so both are always
 * sent even when the operator never touched them.
 */
export default function OrganizerPackageFormPage() {
  const { id } = useParams()
  const packageId = id ? Number(id) : null
  const navigate = useNavigate()

  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [price, setPrice] = useState('')
  const [eventType, setEventType] = useState(EVENT_TYPES[0])
  const [status, setStatus] = useState('active')
  const [image, setImage] = useState('')
  const [loading, setLoading] = useState(!!packageId)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!packageId) return
    getPackageDetail(packageId)
      .then((p: OrganizerPackage) => {
        setName(p.name ?? '')
        setDescription(p.description ?? '')
        setPrice(String(p.price ?? ''))
        setEventType(p.event_type ?? p.category ?? EVENT_TYPES[0])
        setStatus(p.status ?? 'active')
        setImage(p.image ?? '')
      })
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load the package'))
      .finally(() => setLoading(false))
  }, [packageId])

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    if (!name.trim()) return setError('Enter a package name.')
    if (!price.trim() || Number(price) < 0) return setError('Enter a valid price.')
    setSaving(true)
    try {
      const payload = {
        name: name.trim(),
        description: description.trim(),
        price: Number(price),
        event_type: eventType,
        status,
        image,
      }
      if (packageId) await updatePackage({ id: packageId, ...payload })
      else await createPackage(payload)
      navigate('/organizer/packages')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not save the package')
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <Spinner label="Loading package…" />

  return (
    <div className="mx-auto max-w-2xl">
      <button onClick={() => navigate('/organizer/packages')} className="mb-4 text-sm text-eventura-blue hover:underline">
        ← Back to packages
      </button>
      <h1 className="text-2xl font-bold text-gray-900">{packageId ? 'Edit package' : 'New package'}</h1>
      <p className="mt-1 text-sm text-gray-500">Set the pricing and the event type clients will filter by.</p>

      <form onSubmit={submit} className="mt-6 space-y-4 rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">{error}</div>
        )}

        <div>
          <label className={label} htmlFor="pkg-name">
            Package name
          </label>
          <input id="pkg-name" className={field} value={name} onChange={(e) => setName(e.target.value)} required />
        </div>

        <div>
          <label className={label} htmlFor="pkg-desc">
            Description
          </label>
          <textarea
            id="pkg-desc"
            rows={4}
            className={field}
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="What is included in this package?"
          />
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className={label} htmlFor="pkg-price">
              Price (₹)
            </label>
            <input
              id="pkg-price"
              type="number"
              min={0}
              step={1000}
              className={field}
              value={price}
              onChange={(e) => setPrice(e.target.value)}
              required
            />
          </div>
          <div>
            <label className={label} htmlFor="pkg-type">
              Event type
            </label>
            <select id="pkg-type" className={field} value={eventType} onChange={(e) => setEventType(e.target.value)}>
              {EVENT_TYPES.map((t) => (
                <option key={t}>{t}</option>
              ))}
            </select>
          </div>
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className={label} htmlFor="pkg-status">
              Status
            </label>
            <select id="pkg-status" className={field} value={status} onChange={(e) => setStatus(e.target.value)}>
              <option value="active">Active</option>
              <option value="inactive">Inactive</option>
            </select>
          </div>
          <div>
            <label className={label} htmlFor="pkg-image">
              Image path
            </label>
            <input
              id="pkg-image"
              className={field}
              value={image}
              onChange={(e) => setImage(e.target.value)}
              placeholder="uploads/packages/…"
            />
          </div>
        </div>

        <div className="flex gap-3 pt-2">
          <button
            type="submit"
            disabled={saving}
            className="flex-1 rounded-lg bg-eventura-blue py-2.5 text-sm font-semibold text-white hover:bg-eventura-blue-dark disabled:opacity-60"
          >
            {saving ? 'Saving…' : packageId ? 'Save changes' : 'Create package'}
          </button>
          <button
            type="button"
            onClick={() => navigate('/organizer/packages')}
            className="rounded-lg border border-gray-200 px-5 py-2.5 text-sm font-medium text-gray-600 hover:bg-gray-50"
          >
            Cancel
          </button>
        </div>
      </form>
    </div>
  )
}
