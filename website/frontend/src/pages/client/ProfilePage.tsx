import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { changePassword, getProfile, updateProfile, uploadProfileImage } from '../../api/profile'
import { getBookingStats } from '../../api/bookings'
import { getUpcomingEvents } from '../../api/profile'
import { ErrorCard, Spinner, StatCard, inr } from '../../components/ui'
import { resolveImageUrl } from '../../config/api'
import type { BookingStats } from '../../types/booking'
import type { ProfileResponseUser, UpcomingEventData } from '../../types/client'

/**
 * ProfileScreen.kt (1354 lines) — header + edit/photo dialogs, stats cards,
 * account info, change password, My Events card, upcoming events, logout.
 * (Theme Settings + Account Settings rows are app-only chrome → kept minimal here.)
 */
export default function ProfilePage() {
  const navigate = useNavigate()
  const { user, signOut, updateUser } = useAuth()
  const [profile, setProfile] = useState<ProfileResponseUser | null>(null)
  const [stats, setStats] = useState<BookingStats | null>(null)
  const [upcoming, setUpcoming] = useState<UpcomingEventData[]>([])
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  // Edit dialog
  const [editOpen, setEditOpen] = useState(false)
  const [form, setForm] = useState({ name: '', email: '', phone: '' })
  // Password dialog
  const [pwOpen, setPwOpen] = useState(false)
  const [pw, setPw] = useState({ current: '', next: '', confirm: '' })
  const [notice, setNotice] = useState<string | null>(null)

  async function load() {
    setLoading(true)
    setError(null)
    try {
      const [p, s, u] = await Promise.allSettled([
        getProfile(),
        getBookingStats(),
        getUpcomingEvents(),
      ])
      if (p.status === 'fulfilled') {
        setProfile(p.value)
        setForm({ name: p.value.name, email: p.value.email, phone: p.value.phone ?? '' })
      } else setError('Could not load profile')
      if (s.status === 'fulfilled') setStats(s.value)
      if (u.status === 'fulfilled') setUpcoming(u.value.slice(0, 5))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  async function saveProfile() {
    try {
      const updated = await updateProfile(form)
      setProfile((p) => ({ ...(p ?? updated), ...form }))
      // keep session user name/email in sync (mirrors TokenManager saveUserData)
      if (user) updateUser({ ...user, ...form })
      setEditOpen(false)
      setNotice('Profile updated ✅')
    } catch (e) {
      setNotice(e instanceof Error ? e.message : 'Update failed')
    }
  }

  async function savePassword() {
    if (pw.next !== pw.confirm) {
      setNotice('Passwords do not match')
      return
    }
    try {
      await changePassword(pw.current, pw.next)
      setPwOpen(false)
      setPw({ current: '', next: '', confirm: '' })
      setNotice('Password changed ✅')
    } catch (e) {
      setNotice(e instanceof Error ? e.message : 'Password change failed')
    }
  }

  async function onPhoto(file: File | undefined) {
    if (!file) return
    try {
      const url = await uploadProfileImage(file)
      setProfile((p) => (p ? { ...p, profile_image: url } : p))
      setNotice('Photo uploaded ✅')
    } catch (e) {
      setNotice(e instanceof Error ? e.message : 'Upload failed')
    }
  }

  if (loading) return <Spinner label="Loading profile…" />
  if (error && !profile) return <ErrorCard message={error} onRetry={load} />

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-800">Profile</h1>

      {notice && (
        <div className="rounded-lg border border-blue-200 bg-blue-50 px-4 py-3 text-sm text-blue-800">{notice}</div>
      )}

      {/* Header card with photo */}
      <div className="flex items-center gap-4 rounded-2xl bg-gradient-to-r from-eventura-blue to-blue-500 p-5 text-white">
        <label className="relative cursor-pointer">
          <div className="flex h-16 w-16 items-center justify-center overflow-hidden rounded-full bg-white/20 text-2xl font-bold">
            {profile?.profile_image ? (
              <img src={resolveImageUrl(profile.profile_image)} alt="" className="h-full w-full object-cover" />
            ) : (
              (profile?.name ?? 'U').charAt(0).toUpperCase()
            )}
          </div>
          <input type="file" accept="image/*" className="hidden" onChange={(e) => onPhoto(e.target.files?.[0])} />
          <span className="absolute -bottom-1 -right-1 rounded-full bg-white p-1 text-xs shadow">📷</span>
        </label>
        <div className="flex-1">
          <div className="text-lg font-bold">{profile?.name}</div>
          <div className="text-sm opacity-90">{profile?.email}</div>
        </div>
        <button
          onClick={() => setEditOpen(true)}
          className="rounded-lg bg-white/15 px-3 py-1.5 text-sm hover:bg-white/25"
        >
          Edit
        </button>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-3 gap-3">
        <StatCard label="Total events" value={stats?.total_events ?? 0} icon="📅" />
        <StatCard label="Upcoming" value={stats?.upcoming ?? 0} icon="⏳" accent="amber" />
        <StatCard label="Completed" value={stats?.completed ?? 0} icon="✅" accent="green" />
      </div>

      {/* Account info */}
      <div className="rounded-2xl border border-gray-100 bg-white p-5 shadow-sm">
        <h2 className="mb-3 font-bold text-gray-800">Account information</h2>
        <dl className="divide-y divide-gray-50 text-sm">
          <InfoRow label="Name" value={profile?.name} />
          <InfoRow label="Email" value={profile?.email} />
          <InfoRow label="Phone" value={profile?.phone} />
          <InfoRow label="Role" value={user?.user_type} />
        </dl>
      </div>

      {/* My Events card → the app's `navController.navigate("my_events")` */}
      <button
        onClick={() => navigate('/client/bookings')}
        className="flex w-full items-center justify-between rounded-2xl border border-gray-100 bg-white p-5 text-left shadow-sm transition hover:border-eventura-blue/40"
      >
        <span>
          <span className="block font-bold text-gray-800">📅 My Events</span>
          <span className="text-sm text-gray-500">View and manage your bookings</span>
        </span>
        <span className="text-eventura-blue">→</span>
      </button>

      {/* Upcoming events */}
      {upcoming.length > 0 && (
        <div className="rounded-2xl border border-gray-100 bg-white p-5 shadow-sm">
          <h2 className="mb-3 font-bold text-gray-800">Upcoming events</h2>
          <div className="space-y-3">
            {upcoming.map((e) => (
              <div key={e.id} className="flex items-center justify-between rounded-lg bg-eventura-surface p-3">
                <div>
                  <div className="text-sm font-semibold text-gray-800">{e.event_name}</div>
                  <div className="text-xs text-gray-500">
                    {e.date} {e.venue ? `· ${e.venue}` : ''}
                  </div>
                </div>
                <span className="text-sm font-bold text-eventura-blue">{inr(e.final_price ?? e.total_amount)}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Settings rows */}
      <div className="rounded-2xl border border-gray-100 bg-white shadow-sm">
        <MenuRow label="🔑 Change password" onClick={() => setPwOpen(true)} />
        <MenuRow label="🔔 Notifications" onClick={() => navigate('/client/notifications')} />
        <MenuRow label="💳 Subscription" onClick={() => navigate('/client/subscription')} />
        <MenuRow label="🤖 AI Recommendations" onClick={() => navigate('/client/ai')} />
        <MenuRow
          label="🚪 Logout"
          danger
          onClick={() => {
            signOut()
            navigate('/login')
          }}
        />
      </div>

      {/* Edit dialog */}
      {editOpen && (
        <Dialog title="Edit profile" onClose={() => setEditOpen(false)}>
          <Input label="Name" value={form.name} onChange={(v) => setForm({ ...form, name: v })} />
          <Input label="Email" value={form.email} onChange={(v) => setForm({ ...form, email: v })} />
          <Input label="Phone" value={form.phone} onChange={(v) => setForm({ ...form, phone: v })} />
          <button
            onClick={saveProfile}
            className="mt-4 w-full rounded-lg bg-eventura-blue py-2.5 font-semibold text-white hover:bg-eventura-blue-dark"
          >
            Save changes
          </button>
        </Dialog>
      )}

      {/* Password dialog */}
      {pwOpen && (
        <Dialog title="Change password" onClose={() => setPwOpen(false)}>
          <Input label="Current password" type="password" value={pw.current} onChange={(v) => setPw({ ...pw, current: v })} />
          <Input label="New password" type="password" value={pw.next} onChange={(v) => setPw({ ...pw, next: v })} />
          <Input label="Confirm new password" type="password" value={pw.confirm} onChange={(v) => setPw({ ...pw, confirm: v })} />
          <button
            onClick={savePassword}
            className="mt-4 w-full rounded-lg bg-eventura-blue py-2.5 font-semibold text-white hover:bg-eventura-blue-dark"
          >
            Change password
          </button>
        </Dialog>
      )}
    </div>
  )
}

function InfoRow({ label, value }: { label: string; value?: string }) {
  return (
    <div className="flex justify-between py-2">
      <dt className="text-gray-500">{label}</dt>
      <dd className="font-medium text-gray-800">{value || '—'}</dd>
    </div>
  )
}

function MenuRow({ label, onClick, danger }: { label: string; onClick: () => void; danger?: boolean }) {
  return (
    <button
      onClick={onClick}
      className={`flex w-full items-center justify-between border-b border-gray-50 px-5 py-4 text-left text-sm font-medium last:border-0 ${
        danger ? 'text-red-600 hover:bg-red-50' : 'text-gray-700 hover:bg-eventura-surface'
      }`}
    >
      {label} <span className="text-gray-400">→</span>
    </button>
  )
}

function Dialog({ title, children, onClose }: { title: string; children: React.ReactNode; onClose: () => void }) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 px-4" onClick={onClose}>
      <div className="w-full max-w-sm rounded-2xl bg-white p-6" onClick={(e) => e.stopPropagation()}>
        <h3 className="mb-4 text-lg font-bold text-gray-800">{title}</h3>
        {children}
      </div>
    </div>
  )
}

function Input({
  label,
  value,
  onChange,
  type = 'text',
}: {
  label: string
  value: string
  onChange: (v: string) => void
  type?: string
}) {
  return (
    <div className="mb-3">
      <label className="mb-1 block text-sm font-medium text-gray-700">{label}</label>
      <input
        type={type}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        className="w-full rounded-lg border border-gray-300 px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-eventura-blue"
      />
    </div>
  )
}
