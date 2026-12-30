import { api } from './client'
import type { NotificationListResponse } from '../types/client'

/** notifications/get_notifications.php — ClientNotificationsActivity */
export async function getNotifications(params?: {
  user_id: number
  category?: string
  is_read?: number
  page?: number
  per_page?: number
}): Promise<NotificationListResponse> {
  const res = await api.get('notifications/get_notifications.php', { params })
  return res.data as NotificationListResponse
}

/** notifications/mark_notification_read.php */
export async function markNotificationRead(notificationId: number, userId: number): Promise<void> {
  const res = await api.post('notifications/mark_notification_read.php', {
    notification_id: notificationId,
    user_id: userId,
  })
  const body = res.data as { success: boolean }
  if (body.success === false) throw new Error('Mark read failed')
}

/** notifications/mark_all_read.php */
export async function markAllRead(userId: number): Promise<void> {
  const res = await api.post('notifications/mark_all_read.php', { user_id: userId })
  const body = res.data as { success: boolean }
  if (body.success === false) throw new Error('Mark all read failed')
}
