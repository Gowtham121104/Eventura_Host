import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useEffect, useState } from 'react'
import { getNotifications } from '../api/notifications'
import { Logo } from '../components/Logo'

/**
 * Client portal shell — mirrors the 3-tab bottom navigation + center AI FAB
 * of EnhancedClientDashboardScreen.kt (Home / Packages / Profile + 🤖 FAB).
 * The tab bar hides on detail/wizard routes (those get a back header instead).
 */
export default function ClientLayout() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [unread, setUnread] = useState(0)

  const TAB_ROUTES = ['/client', '/client/packages', '/client/profile']
  const showTabBar = TAB_ROUTES.includes(location.pathname)

  // Unread badge — the app hardcodes `unreadCount = 5 // TODO`; we fetch for real
  useEffect(() => {
    if (!user) return
    getNotifications({ user_id: user.id, is_read: 0, per_page: 50 })
      .then((r) => setUnread(r.unread_count ?? r.notifications.filter((n) => !n.is_read).length))
      .catch(() => setUnread(0))
  }, [user, location.pathname])

  return (
    <div className="min-h-screen bg-eventura-surface pb-16">
      {/* Top bar — mirrors the dashboard header (title + bell + logout) */}
      <header className="sticky top-0 z-30 bg-eventura-blue text-white shadow">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-4 py-3">
          <button onClick={() => navigate('/client')} className="flex items-center">
            <Logo size={30} />
          </button>
          <div className="flex items-center gap-3">
            <button
              onClick={() => navigate('/client/notifications')}
              className="relative rounded-lg p-2 hover:bg-white/15"
              aria-label="Notifications"
            >
              🔔
              {unread > 0 && (
                <span className="absolute -right-1 -top-1 flex h-5 min-w-5 items-center justify-center rounded-full bg-red-500 px-1 text-[10px] font-bold">
                  {unread > 99 ? '99+' : unread}
                </span>
              )}
            </button>
            <span className="hidden text-sm opacity-90 sm:inline">{user?.name}</span>
            <button
              onClick={() => {
                signOut()
                navigate('/login')
              }}
              className="rounded-lg bg-white/15 px-3 py-1.5 text-sm hover:bg-white/25"
            >
              Logout
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-5xl px-4 py-6">
        <Outlet />
      </main>

      {/* Bottom nav + center AI FAB */}
      {showTabBar && (
        <nav className="fixed bottom-0 left-0 right-0 z-30 border-t border-gray-200 bg-white shadow-[0_-4px_12px_rgba(0,0,0,0.06)]">
          <div className="relative mx-auto flex max-w-5xl items-center justify-around px-2">
            <TabItem to="/client" label="Home" icon="🏠" />
            <TabItem to="/client/packages" label="Packages" icon="📦" />
            {/* Center FAB — the app navigates to rag_recommendations/wedding/250000 */}
            <button
              onClick={() => navigate('/client/ai')}
              className="-mt-7 flex h-14 w-14 items-center justify-center rounded-full bg-eventura-gold text-2xl shadow-lg transition hover:scale-105"
              aria-label="AI recommendations"
            >
              🤖
            </button>
            <TabItem to="/client/profile" label="Profile" icon="👤" />
          </div>
        </nav>
      )}
    </div>
  )
}

function TabItem({ to, label, icon }: { to: string; label: string; icon: string }) {
  return (
    <NavLink
      to={to}
      end={to === '/client'}
      className={({ isActive }) =>
        `flex flex-col items-center gap-0.5 px-4 py-2 text-xs font-medium transition ${
          isActive ? 'text-eventura-blue' : 'text-gray-500 hover:text-gray-700'
        }`
      }
    >
      <span className="text-lg">{icon}</span>
      {label}
    </NavLink>
  )
}
