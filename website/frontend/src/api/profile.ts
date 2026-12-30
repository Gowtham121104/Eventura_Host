import { api } from './client'
import type { ProfileResponseUser, UpcomingEventData } from '../types/client'

/** get_profile.php — note: response key is `user`, not `data` */
export async function getProfile(): Promise<ProfileResponseUser> {
  const res = await api.get('get_profile.php')
  const body = res.data as { success: boolean; message?: string; user?: ProfileResponseUser }
  if (!body.user) throw new Error(body.message ?? 'Profile not found')
  return body.user
}

/** update_profile.php — form-urlencoded (name, email, phone) */
export async function updateProfile(input: { name: string; email: string; phone: string }): Promise<ProfileResponseUser> {
  const res = await api.post(
    'update_profile.php',
    new URLSearchParams(input).toString(),
    { headers: { 'Content-Type': 'application/x-www-form-urlencoded' } },
  )
  const body = res.data as { success: boolean; message?: string; data?: { user?: ProfileResponseUser } }
  if (body.success === false) throw new Error(body.message ?? 'Update failed')
  return body.data?.user ?? { ...input, id: 0 }
}

/** change_password.php — form: current_password, new_password */
export async function changePassword(currentPassword: string, newPassword: string): Promise<void> {
  const res = await api.post(
    'change_password.php',
    new URLSearchParams({ current_password: currentPassword, new_password: newPassword }).toString(),
    { headers: { 'Content-Type': 'application/x-www-form-urlencoded' } },
  )
  const body = res.data as { success: boolean; message?: string }
  if (body.success === false) throw new Error(body.message ?? 'Password change failed')
}

/** upload_profile_image.php — multipart, part name `image` */
export async function uploadProfileImage(file: File): Promise<string> {
  const form = new FormData()
  form.append('image', file)
  const res = await api.post('upload_profile_image.php', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  const body = res.data as { success: boolean; message?: string; user?: { profile_image?: string }; data?: { imageUrl?: string } }
  if (body.success === false) throw new Error(body.message ?? 'Upload failed')
  return body.data?.imageUrl ?? body.user?.profile_image ?? ''
}

/** get_upcoming_events.php → UpcomingEventsResponse {success, message, data[]} */
export async function getUpcomingEvents(): Promise<UpcomingEventData[]> {
  const res = await api.get('get_upcoming_events.php')
  const body = res.data as { success: boolean; data?: UpcomingEventData[] }
  return body.data ?? []
}
