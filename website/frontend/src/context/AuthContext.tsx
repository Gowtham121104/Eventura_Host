import { createContext, useContext, useEffect, useState, type ReactNode } from 'react'
import { session, type SessionUser } from '../api/client'

interface AuthContextValue {
  user: SessionUser | null
  isLoggedIn: boolean
  /** login/register set the session; logout clears it (mirrors AuthViewModel.logout) */
  signIn: (token: string, user: SessionUser) => void
  /** update stored user without touching the token (profile edits) */
  updateUser: (user: SessionUser) => void
  signOut: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<SessionUser | null>(() => session.getUser())

  // Keep in sync across browser tabs
  useEffect(() => {
    const onStorage = () => setUser(session.getUser())
    window.addEventListener('storage', onStorage)
    return () => window.removeEventListener('storage', onStorage)
  }, [])

  const value: AuthContextValue = {
    user,
    isLoggedIn: !!user && session.isLoggedIn(),
    signIn: (token, u) => {
      session.setToken(token)
      session.setUser(u)
      setUser(u)
    },
    updateUser: (u) => {
      session.setUser(u)
      setUser(u)
    },
    signOut: () => {
      session.clearAll()
      setUser(null)
    },
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}

/** Default landing route per role — mirrors LoginActivity.kt role routing. */
export function homeForRole(role: SessionUser['user_type']): string {
  if (role === 'organizer' || role === 'admin') return '/organizer'
  return '/client'
}
