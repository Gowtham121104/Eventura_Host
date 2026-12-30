import { api } from './client'

/** submit_review.php — ReviewRequest.kt {booking_type, booking_id, user_id, vendor_id, rating, comment} */
export async function submitReview(input: {
  booking_type: 'service' | 'package'
  booking_id: number
  user_id: number
  vendor_id?: number
  rating: number
  comment: string
}): Promise<void> {
  const res = await api.post('submit_review.php', input)
  const body = res.data as { success: boolean; message?: string }
  if (body.success === false) throw new Error(body.message ?? 'Review failed')
}
