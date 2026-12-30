import axios, { AxiosError } from 'axios'
import { API_BASE_URL } from '../config/api'

const TOKEN_KEY = 'eventura_auth_token'
const USER_KEY = 'eventura_user'

export interface SessionUser {
  id: number
  name: string
  email: string
  phone?: string
  user_type: 'client' | 'organizer' | 'admin'
}

/** Token + user persistence — mirrors Android TokenManager.kt (SharedPreferences). */
export const session = {
  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY)
  },
  setToken(token: string) {
    localStorage.setItem(TOKEN_KEY, token)
  },
  getUser(): SessionUser | null {
    const raw = localStorage.getItem(USER_KEY)
    if (!raw) return null
    try {
      return JSON.parse(raw) as SessionUser
    } catch {
      return null
    }
  },
  setUser(user: SessionUser) {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  },
  isLoggedIn(): boolean {
    return !!localStorage.getItem(TOKEN_KEY)
  },
  clearAll() {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  },
}

/** Single axios instance — mirrors NetworkModule.kt + AuthInterceptor.kt. */
export const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
})

// Attach Bearer token (same behavior as AuthInterceptor.kt: skip on login/register)
api.interceptors.request.use((config) => {
  const url = config.url ?? ''
  const token = session.getToken()
  if (token && !url.includes('/auth/login') && !url.includes('/auth/register')) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Global 401 handling — the token is invalid or expired: clear the session and
// send the user back to /login (the route guard would do this on the next
// render anyway; redirecting immediately avoids one failed render).
api.interceptors.response.use(
  (res) => res,
  (error: AxiosError) => {
    if (error.response?.status === 401 && session.isLoggedIn()) {
      session.clearAll()
      if (!window.location.pathname.startsWith('/login')) {
        window.location.assign('/login')
      }
    }
    return Promise.reject(error)
  },
)

/** Standard envelope returned by the PHP backend. */
export interface ApiEnvelope<T> {
  success: boolean
  message?: string
  data?: T
}

/** Normalize the backend's inconsistent response shapes (some endpoints return data flat, some nested). */
export function unwrap<T>(res: { data: unknown }): T {
  const body = res.data as ApiEnvelope<T> & T
  if (body && typeof body === 'object' && 'success' in body && 'data' in body && body.data !== undefined) {
    return body.data as T
  }
  return body as T
}
