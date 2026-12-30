import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { Logo } from '../components/Logo'

/**
 * Organizer portal shell — a sidebar equivalent of OrganizerNavigationHost.kt,
 * whose bottom nav is Dashboard | Events | Bookings | Services | Profile.
 * Packages and Venues sit alongside them because the app reaches those two
 * from dashboard quick actions rather than from the tab bar.
 */
const NAV = [
  { to: '/organizer', label: 'Dashboard', icon: '📊', end: true },
  { to: '/organizer/events', label: 'Events', icon: '📅' },
  { to: '/organizer/bookings', label: 'Bookings', icon: '📝' },
  { to: '/organizer/packages', label: 'Packages', icon: '📦' },
  { to: '/organizer/services', label: 'Services', icon: '🧰' },
  { to: '/organizer/venues', label: 'Venues', icon: '🏛️' },
  { to: '/organizer/profile', label: 'Profile', icon: '👤' },
]

export default function OrganizerLayout() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()
  const [open, setOpen] = useState(false)

  return (
    <div className="min-h-screen bg-eventura-surface lg:flex">
      {/* Sidebar — static on desktop, a drawer on mobile */}
      <aside
        className={`fixed inset-y-0 left-0 z-40 w-64 transform border-r border-gray-200 bg-white transition-transform lg:sticky lg:top-0 lg:h-screen lg:translate-x-0 ${
          open ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex h-16 items-center justify-between border-b border-gray-100 px-5">
          <button onClick={() => navigate('/organizer')} className="flex items-center gap-2">
            <Logo size={28} />
            <span className="text-sm font-bold text-gray-800">Organizer</span>
          </button>
          <button className="text-gray-400 lg:hidden" onClick={() => setOpen(false)} aria-label="Close menu">
            ✕
          </button>
        </div>

        <nav className="space-y-1 p-3">
          {NAV.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              onClick={() => setOpen(false)}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${
                  isActive
                    ? 'bg-eventura-blue text-white shadow-sm'
                    : 'text-gray-600 hover:bg-gray-100 hover:text-gray-900'
                }`
              }
            >
              <span className="text-base">{item.icon}</span>
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="absolute inset-x-0 bottom-0 border-t border-gray-100 p-4">
          <p className="truncate text-sm font-semibold text-gray-800">{user?.name}</p>
          <p className="truncate text-xs text-gray-500">{user?.email}</p>
          <button
            onClick={() => {
              signOut()
              navigate('/login')
            }}
            className="mt-3 w-full rounded-lg border border-gray-200 px-3 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
          >
            Logout
          </button>
        </div>
      </aside>

      {open && (
        <div className="fixed inset-0 z-30 bg-black/40 lg:hidden" onClick={() => setOpen(false)} aria-hidden />
      )}

      <div className="flex min-h-screen flex-1 flex-col">
        {/* Mobile top bar */}
        <header className="sticky top-0 z-20 flex items-center gap-3 border-b border-gray-200 bg-white px-4 py-3 lg:hidden">
          <button onClick={() => setOpen(true)} className="rounded-lg border border-gray-200 px-3 py-1.5 text-sm" aria-label="Open menu">
            ☰
          </button>
          <span className="text-sm font-semibold text-gray-800">Eventura Organizer</span>
        </header>

        <main className="flex-1 px-4 py-6 lg:px-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
