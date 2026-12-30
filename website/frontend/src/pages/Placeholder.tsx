import { Link } from 'react-router-dom'
import { useAuth, homeForRole } from '../context/AuthContext'

/** Temporary shell shown until each portal's pages are built (Phase 1/3/5). */
export default function Placeholder({ title, hint }: { title: string; hint: string }) {
  const { user, signOut } = useAuth()

  return (
    <div className="min-h-screen bg-eventura-surface flex flex-col">
      <header className="bg-eventura-blue text-white px-6 py-4 flex items-center justify-between">
        <span className="text-xl font-bold">Eventura — {title}</span>
        <div className="flex items-center gap-4 text-sm">
          <span className="opacity-90">
            {user?.name} ({user?.user_type})
          </span>
          <button
            onClick={() => signOut()}
            className="rounded-lg bg-white/15 hover:bg-white/25 px-3 py-1.5 transition"
          >
            Logout
          </button>
        </div>
      </header>

      <main className="flex-1 flex items-center justify-center px-4">
        <div className="bg-white rounded-2xl shadow-lg p-10 max-w-lg text-center">
          <div className="text-5xl mb-4">🚧</div>
          <h2 className="text-2xl font-bold text-gray-800">{title}</h2>
          <p className="text-gray-500 mt-2">{hint}</p>
          <p className="text-sm text-gray-400 mt-4">This area is being prepared and will be available shortly.</p>
          <Link
            to={user ? homeForRole(user.user_type) : '/login'}
            className="inline-block mt-6 text-eventura-blue font-medium hover:underline"
          >
            ← Back
          </Link>
        </div>
      </main>
    </div>
  )
}
