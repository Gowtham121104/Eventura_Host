import { api, type SessionUser } from './client'

/** POST auth/login.php — same payload/response as LoginViewModel in the app. */
export async function login(email: string, password: string): Promise<{ token: string; user: SessionUser }> {
  const res = await api.post('auth/login.php', { email, password })
  const body = res.data as {
    success: boolean
    message?: string
    data?: { token?: string; user?: SessionUser } & Partial<SessionUser> & { token?: string }
    token?: string
    user?: SessionUser
  }
  if (body.success === false) throw new Error(body.message ?? 'Login failed')

  // Backend returns either {data:{token,user}} or flat {token,user}
  const token = body.data?.token ?? body.token
  const user = (body.data?.user ?? body.user) as SessionUser | undefined
  if (!token || !user) throw new Error(body.message ?? 'Malformed login response')
  return { token, user }
}

/** POST auth/register.php */
export async function register(input: {
  name: string
  email: string
  phone: string
  password: string
  role: 'client' | 'organizer'
}): Promise<{ token: string; user: SessionUser }> {
  const res = await api.post('auth/register.php', input)
  const body = res.data as {
    success: boolean
    message?: string
    data?: { token?: string; user?: SessionUser }
    token?: string
    user?: SessionUser
  }
  if (body.success === false) throw new Error(body.message ?? 'Registration failed')

  const token = body.data?.token ?? body.token
  const user = (body.data?.user ?? body.user) as SessionUser | undefined
  if (!token || !user) throw new Error(body.message ?? 'Malformed register response')
  return { token, user }
}

export type { SessionUser }
