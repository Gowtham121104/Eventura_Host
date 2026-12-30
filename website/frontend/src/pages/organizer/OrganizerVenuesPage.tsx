import { useEffect, useState, type FormEvent } from 'react'
import { addVenue, deleteVenue, editVenue, getVenues } from '../../api/organizer'
import { Spinner, EmptyState, inr } from '../../components/ui'
import { resolveImageUrl } from '../../config/api'
import type { Venue } from '../../types/booking'

const field =
  'w-full rounded-lg border border-gray-200 px-3 py-2 text-sm outline-none focus:border-eventura-blue focus:ring-2 focus:ring-eventura-blue/20'
const label = 'mb-1 block text-sm font-medium text-gray-700'

const emptyForm = { name: '', address: '', city: '', amount: '' }

/**
 * OrganizerVenuesScreen.kt — venue CRUD. add_venue/edit_venue accept base64
 * images; the file input below converts to a data URL the same way the app's
 * image picker does.
 */
export default function OrganizerVenuesPage() {
  const [venues, setVenues] = useState<Venue[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [showForm, setShowForm] = useState(false)
  const [images, setImages] = useState<string[]>([])
  const [saving, setSaving] = useState(false)
  const [busy, setBusy] = useState<number | null>(null)

  const load = () => {
    setLoading(true)
    setError('')
    getVenues()
      .then(setVenues)
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load venues'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  const openCreate = () => {
    setForm(emptyForm)
    setEditingId(null)
    setImages([])
    setShowForm(true)
  }

  const openEdit = (v: Venue) => {
    setForm({ name: v.name, address: v.address, city: v.city, amount: String(v.amount ?? '') })
    setEditingId(v.id)
    setImages(v.images ?? [])
    setShowForm(true)
  }

  const onFiles = (files: FileList | null) => {
    if (!files) return
    void Promise.all(
      Array.from(files)
        .slice(0, 4)
        .map(
          (file) =>
            new Promise<string>((resolve, reject) => {
              const reader = new FileReader()
              reader.onload = () => resolve(String(reader.result))
              reader.onerror = () => reject(new Error('Could not read the image'))
              reader.readAsDataURL(file)
            }),
        ),
    )
      .then(setImages)
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not read the image'))
  }

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    if (!form.name.trim()) return setError('Enter a venue name.')
    if (!form.city.trim()) return setError('Enter a city.')

    setSaving(true)
    try {
      const payload = {
        name: form.name.trim(),
        address: form.address.trim(),
        city: form.city.trim(),
        amount: Number(form.amount || 0),
        images,
      }
      if (editingId) {
        await editVenue({ id: editingId, ...payload })
      } else {
        await addVenue(payload)
      }
      setShowForm(false)
      load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not save the venue')
    } finally {
      setSaving(false)
    }
  }

  const remove = async (v: Venue) => {
    if (!window.confirm(`Delete "${v.name}"?`)) return
    setBusy(v.id)
    try {
      await deleteVenue(v.id)
      setVenues((prev) => prev.filter((x) => x.id !== v.id))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not delete the venue')
    } finally {
      setBusy(null)
    }
  }

  if (loading) return <Spinner label="Loading venues…" />

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Venues</h1>
          <p className="text-sm text-gray-500">{venues.length} venues available to book.</p>
        </div>
        <button
          onClick={openCreate}
          className="rounded-lg bg-eventura-blue px-4 py-2 text-sm font-semibold text-white hover:bg-eventura-blue-dark"
        >
          + Add venue
        </button>
      </div>

      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">{error}</div>
      )}

      {showForm && (
        <form onSubmit={submit} className="space-y-4 rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
          <h2 className="font-semibold text-gray-800">{editingId ? 'Edit venue' : 'New venue'}</h2>
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className={label} htmlFor="v-name">
                Venue name
              </label>
              <input
                id="v-name"
                className={field}
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                required
              />
            </div>
            <div>
              <label className={label} htmlFor="v-city">
                City
              </label>
              <input
                id="v-city"
                className={field}
                value={form.city}
                onChange={(e) => setForm({ ...form, city: e.target.value })}
                required
              />
            </div>
          </div>
          <div>
            <label className={label} htmlFor="v-address">
              Address
            </label>
            <input
              id="v-address"
              className={field}
              value={form.address}
              onChange={(e) => setForm({ ...form, address: e.target.value })}
            />
          </div>
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className={label} htmlFor="v-amount">
                Price (₹)
              </label>
              <input
                id="v-amount"
                type="number"
                min={0}
                className={field}
                value={form.amount}
                onChange={(e) => setForm({ ...form, amount: e.target.value })}
              />
            </div>
            <div>
              <label className={label} htmlFor="v-images">
                Photos
              </label>
              <input
                id="v-images"
                type="file"
                accept="image/*"
                multiple
                className={field}
                onChange={(e) => onFiles(e.target.files)}
              />
            </div>
          </div>
          {images.length > 0 && (
            <div className="flex gap-2">
              {images.map((src, i) => (
                <img key={i} src={resolveImageUrl(src)} alt="" className="h-16 w-16 rounded-lg object-cover" />
              ))}
            </div>
          )}
          <div className="flex gap-3">
            <button
              type="submit"
              disabled={saving}
              className="rounded-lg bg-eventura-blue px-5 py-2 text-sm font-semibold text-white hover:bg-eventura-blue-dark disabled:opacity-60"
            >
              {saving ? 'Saving…' : editingId ? 'Save changes' : 'Add venue'}
            </button>
            <button
              type="button"
              onClick={() => setShowForm(false)}
              className="rounded-lg border border-gray-200 px-5 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
            >
              Cancel
            </button>
          </div>
        </form>
      )}

      {venues.length === 0 ? (
        <EmptyState icon="🏛️" title="No venues yet" subtitle="Add the spaces where your events happen." />
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {venues.map((v) => (
            <article key={v.id} className="overflow-hidden rounded-xl border border-gray-100 bg-white shadow-sm">
              <div className="h-32 bg-gray-100">
                {(v.images?.length ?? 0) > 0 || v.image_path ? (
                  <img
                    src={resolveImageUrl(v.images?.[0] ?? v.image_path)}
                    alt=""
                    className="h-full w-full object-cover"
                    loading="lazy"
                  />
                ) : (
                  <div className="flex h-full items-center justify-center text-3xl">🏛️</div>
                )}
              </div>
              <div className="p-4">
                <h3 className="font-semibold text-gray-800">{v.name}</h3>
                <p className="mt-0.5 text-sm text-gray-500">
                  {v.address && `${v.address}, `}
                  {v.city}
                </p>
                <p className="mt-2 font-bold text-eventura-blue">{inr(v.amount)}</p>
                <div className="mt-3 flex gap-2">
                  <button
                    onClick={() => openEdit(v)}
                    className="flex-1 rounded-lg border border-gray-200 py-1.5 text-sm font-medium text-gray-600 hover:bg-gray-50"
                  >
                    Edit
                  </button>
                  <button
                    onClick={() => remove(v)}
                    disabled={busy === v.id}
                    className="flex-1 rounded-lg border border-red-200 py-1.5 text-sm font-medium text-red-600 hover:bg-red-50 disabled:opacity-50"
                  >
                    {busy === v.id ? 'Deleting…' : 'Delete'}
                  </button>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  )
}
