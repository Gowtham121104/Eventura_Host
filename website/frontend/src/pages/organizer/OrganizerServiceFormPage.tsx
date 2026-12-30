import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { createService, getServiceDetail, updateService } from '../../api/organizer'
import { Spinner } from '../../components/ui'
import type { OrganizerService } from '../../types/organizer'

/**
 * Category values are constrained by create_service.php, which rejects
 * anything outside this list — the select mirrors that whitelist exactly.
 */
const CATEGORIES = ['PHOTOGRAPHY', 'CATERING', 'DECORATION', 'DJ', 'VIDEOGRAPHY', 'VENUE', 'ENTERTAINMENT']

const field =
  'w-full rounded-lg border border-gray-200 px-3 py-2 text-sm outline-none focus:border-eventura-blue focus:ring-2 focus:ring-eventura-blue/20'
const label = 'mb-1 block text-sm font-medium text-gray-700'

/** Combined CreateServiceScreen.kt + EditServiceScreen.kt. */
export default function OrganizerServiceFormPage() {
  const { id } = useParams()
  const serviceId = id ? Number(id) : null
  const navigate = useNavigate()

  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [category, setCategory] = useState(CATEGORIES[0])
  const [price, setPrice] = useState('')
  const [features, setFeatures] = useState('')
  const [loading, setLoading] = useState(!!serviceId)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!serviceId) return
    getServiceDetail(serviceId)
      .then((s: OrganizerService) => {
        setName(s.name ?? '')
        setDescription(s.description ?? '')
        setCategory(s.category ?? CATEGORIES[0])
        setPrice(String(s.basePrice ?? s.base_price ?? ''))
        setFeatures((s.features ?? []).join('\n'))
      })
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load the service'))
      .finally(() => setLoading(false))
  }, [serviceId])

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    if (!name.trim()) return setError('Enter a service name.')
    if (!description.trim()) return setError('Enter a description.')
    if (price.trim() === '' || Number(price) < 0) return setError('Enter a valid price.')

    setSaving(true)
    try {
      const payload = {
        name: name.trim(),
        description: description.trim(),
        category,
        base_price: Number(price),
        features: features
          .split('\n')
          .map((f) => f.trim())
          .filter(Boolean),
      }
      if (serviceId) await updateService({ service_id: serviceId, ...payload })
      else await createService(payload)
      navigate('/organizer/services')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not save the service')
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <Spinner label="Loading service…" />

  return (
    <div className="mx-auto max-w-2xl">
      <button onClick={() => navigate('/organizer/services')} className="mb-4 text-sm text-eventura-blue hover:underline">
        ← Back to services
      </button>
      <h1 className="text-2xl font-bold text-gray-900">{serviceId ? 'Edit service' : 'New service'}</h1>
      <p className="mt-1 text-sm text-gray-500">Services are the bookable line items inside your packages.</p>

      <form onSubmit={submit} className="mt-6 space-y-4 rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">{error}</div>
        )}

        <div>
          <label className={label} htmlFor="svc-name">
            Service name
          </label>
          <input id="svc-name" className={field} value={name} onChange={(e) => setName(e.target.value)} required />
        </div>

        <div>
          <label className={label} htmlFor="svc-desc">
            Description
          </label>
          <textarea
            id="svc-desc"
            rows={3}
            className={field}
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            required
          />
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className={label} htmlFor="svc-cat">
              Category
            </label>
            <select id="svc-cat" className={field} value={category} onChange={(e) => setCategory(e.target.value)}>
              {CATEGORIES.map((c) => (
                <option key={c}>{c}</option>
              ))}
            </select>
          </div>
          <div>
            <label className={label} htmlFor="svc-price">
              Base price (₹)
            </label>
            <input
              id="svc-price"
              type="number"
              min={0}
              step={500}
              className={field}
              value={price}
              onChange={(e) => setPrice(e.target.value)}
              required
            />
          </div>
        </div>

        <div>
          <label className={label} htmlFor="svc-features">
            Features <span className="font-normal text-gray-400">(one per line)</span>
          </label>
          <textarea
            id="svc-features"
            rows={4}
            className={field}
            value={features}
            onChange={(e) => setFeatures(e.target.value)}
            placeholder={'Same-day edits\nOnline gallery'}
          />
        </div>

        <div className="flex gap-3 pt-2">
          <button
            type="submit"
            disabled={saving}
            className="flex-1 rounded-lg bg-eventura-blue py-2.5 text-sm font-semibold text-white hover:bg-eventura-blue-dark disabled:opacity-60"
          >
            {saving ? 'Saving…' : serviceId ? 'Save changes' : 'Create service'}
          </button>
          <button
            type="button"
            onClick={() => navigate('/organizer/services')}
            className="rounded-lg border border-gray-200 px-5 py-2.5 text-sm font-medium text-gray-600 hover:bg-gray-50"
          >
            Cancel
          </button>
        </div>
      </form>
    </div>
  )
}
