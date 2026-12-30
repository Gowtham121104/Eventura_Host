import { useEffect, useState, type FormEvent } from 'react'
import { getOrganizerProfile, updateOrganizerProfile } from '../../api/organizer'
import { Spinner, ErrorCard, StarRating } from '../../components/ui'
import { api } from '../../api/client'
import type { OrganizerProfile } from '../../types/organizer'

const field =
  'w-full rounded-lg border border-gray-200 px-3 py-2 text-sm outline-none focus:border-eventura-blue focus:ring-2 focus:ring-eventura-blue/20'
const label = 'mb-1 block text-sm font-medium text-gray-700'

/**
 * EditOrganizerProfileScreen.kt + Changepasswordscreen.kt on one page.
 * update_organizer_profile.php validates businessName / email / phone and
 * rejects an email already owned by another account.
 */
export default function OrganizerProfilePage() {
  const [profile, setProfile] = useState<OrganizerProfile | null>(null)
  const [form, setForm] = useState({
    businessName: '',
    email: '',
    phone: '',
    description: '',
    website: '',
    address: '',
    city: '',
    state: '',
    country: '',
    zipCode: '',
  })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [saved, setSaved] = useState('')
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    getOrganizerProfile()
      .then((p) => {
        setProfile(p)
        setForm({
          businessName: p.businessName ?? '',
          email: p.email ?? '',
          phone: p.phone ?? '',
          description: p.description ?? '',
          website: p.website ?? '',
          address: p.address ?? '',
          city: p.city ?? '',
          state: p.state ?? '',
          country: p.country ?? '',
          zipCode: p.zipCode ?? '',
        })
      })
      .catch((err: unknown) => setError(err instanceof Error ? err.message : 'Could not load the profile'))
      .finally(() => setLoading(false))
  }, [])

  const set = (k: keyof typeof form) => (e: { target: { value: string } }) =>
    setForm((f) => ({ ...f, [k]: e.target.value }))

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    setSaved('')
    if (!form.businessName.trim()) return setError('Business name is required.')
    if (!form.email.trim()) return setError('Email is required.')
    if (!form.phone.trim()) return setError('Phone number is required.')

    setSaving(true)
    try {
      const updated = await updateOrganizerProfile(form)
      setProfile((p) => ({ ...p, ...form, ...updated }))
      setSaved('Profile saved.')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not save the profile')
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <Spinner label="Loading profile…" />
  if (error && !profile) return <ErrorCard message={error} />

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Profile</h1>
        <p className="text-sm text-gray-500">How your business appears to clients.</p>
      </div>

      {profile && (
        <div className="flex items-center gap-4 rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
          <div className="flex h-14 w-14 items-center justify-center rounded-full bg-eventura-blue text-xl font-bold text-white">
            {(profile.businessName ?? 'E').charAt(0).toUpperCase()}
          </div>
          <div>
            <p className="font-semibold text-gray-800">{profile.businessName}</p>
            <div className="flex items-center gap-2 text-sm text-gray-500">
              <StarRating rating={Number(profile.averageRating ?? 0)} />
              <span>
                {Number(profile.averageRating ?? 0).toFixed(1)} · {profile.totalReviews ?? 0} reviews
              </span>
            </div>
          </div>
        </div>
      )}

      <form onSubmit={submit} className="space-y-4 rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
        {(error || saved) && (
          <div
            className={`rounded-lg border px-4 py-3 text-sm ${
              error ? 'border-red-200 bg-red-50 text-red-700' : 'border-emerald-200 bg-emerald-50 text-emerald-700'
            }`}
          >
            {error || saved}
          </div>
        )}

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className={label} htmlFor="p-biz">
              Business name
            </label>
            <input id="p-biz" className={field} value={form.businessName} onChange={set('businessName')} required />
          </div>
          <div>
            <label className={label} htmlFor="p-phone">
              Phone
            </label>
            <input id="p-phone" className={field} value={form.phone} onChange={set('phone')} required />
          </div>
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className={label} htmlFor="p-email">
              Email
            </label>
            <input id="p-email" type="email" className={field} value={form.email} onChange={set('email')} required />
          </div>
          <div>
            <label className={label} htmlFor="p-web">
              Website
            </label>
            <input id="p-web" className={field} value={form.website} onChange={set('website')} />
          </div>
        </div>

        <div>
          <label className={label} htmlFor="p-desc">
            About your business
          </label>
          <textarea id="p-desc" rows={4} className={field} value={form.description} onChange={set('description')} />
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className={label} htmlFor="p-addr">
              Address
            </label>
            <input id="p-addr" className={field} value={form.address} onChange={set('address')} />
          </div>
          <div>
            <label className={label} htmlFor="p-city">
              City
            </label>
            <input id="p-city" className={field} value={form.city} onChange={set('city')} />
          </div>
        </div>

        <div className="grid gap-4 sm:grid-cols-3">
          <div>
            <label className={label} htmlFor="p-state">
              State
            </label>
            <input id="p-state" className={field} value={form.state} onChange={set('state')} />
          </div>
          <div>
            <label className={label} htmlFor="p-country">
              Country
            </label>
            <input id="p-country" className={field} value={form.country} onChange={set('country')} />
          </div>
          <div>
            <label className={label} htmlFor="p-zip">
              ZIP code
            </label>
            <input id="p-zip" className={field} value={form.zipCode} onChange={set('zipCode')} />
          </div>
        </div>

        <button
          type="submit"
          disabled={saving}
          className="w-full rounded-lg bg-eventura-blue py-2.5 text-sm font-semibold text-white hover:bg-eventura-blue-dark disabled:opacity-60"
        >
          {saving ? 'Saving…' : 'Save profile'}
        </button>
      </form>

      <ChangePasswordCard />
    </div>
  )
}

function ChangePasswordCard() {
  const [current, setCurrent] = useState('')
  const [next, setNext] = useState('')
  const [confirm, setConfirm] = useState('')
  const [msg, setMsg] = useState<{ kind: 'ok' | 'err'; text: string } | null>(null)
  const [saving, setSaving] = useState(false)

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setMsg(null)
    if (next.length < 6) return setMsg({ kind: 'err', text: 'The new password must be at least 6 characters.' })
    if (next !== confirm) return setMsg({ kind: 'err', text: 'The two passwords do not match.' })

    setSaving(true)
    try {
      const body = new URLSearchParams({ current_password: current, new_password: next })
      const res = await api.post('change_password.php', body.toString(), {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      })
      const data = res.data as { success?: boolean; message?: string }
      if (data.success === false) throw new Error(data.message ?? 'Could not change the password')
      setMsg({ kind: 'ok', text: 'Password updated.' })
      setCurrent('')
      setNext('')
      setConfirm('')
    } catch (err) {
      setMsg({ kind: 'err', text: err instanceof Error ? err.message : 'Could not change the password' })
    } finally {
      setSaving(false)
    }
  }

  return (
    <form onSubmit={submit} className="space-y-4 rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
      <div>
        <h2 className="font-semibold text-gray-800">Change password</h2>
        <p className="text-sm text-gray-500">Use a password you have not used before.</p>
      </div>

      {msg && (
        <div
          className={`rounded-lg border px-4 py-3 text-sm ${
            msg.kind === 'ok'
              ? 'border-emerald-200 bg-emerald-50 text-emerald-700'
              : 'border-red-200 bg-red-50 text-red-700'
          }`}
        >
          {msg.text}
        </div>
      )}

      <div>
        <label className={label} htmlFor="cp-current">
          Current password
        </label>
        <input
          id="cp-current"
          type="password"
          className={field}
          value={current}
          onChange={(e) => setCurrent(e.target.value)}
          required
        />
      </div>
      <div className="grid gap-4 sm:grid-cols-2">
        <div>
          <label className={label} htmlFor="cp-next">
            New password
          </label>
          <input
            id="cp-next"
            type="password"
            className={field}
            value={next}
            onChange={(e) => setNext(e.target.value)}
            required
          />
        </div>
        <div>
          <label className={label} htmlFor="cp-confirm">
            Confirm new password
          </label>
          <input
            id="cp-confirm"
            type="password"
            className={field}
            value={confirm}
            onChange={(e) => setConfirm(e.target.value)}
            required
          />
        </div>
      </div>

      <button
        type="submit"
        disabled={saving}
        className="w-full rounded-lg border border-eventura-blue py-2.5 text-sm font-semibold text-eventura-blue hover:bg-blue-50 disabled:opacity-60"
      >
        {saving ? 'Updating…' : 'Update password'}
      </button>
    </form>
  )
}
