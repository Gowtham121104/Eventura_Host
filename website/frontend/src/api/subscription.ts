import { api } from './client'
import type { CreateSubscriptionRequest, SubscriptionPlan, UserSubscriptionData } from '../types/subscription'

/** subscription/get_plans.php → SubscriptionPlansResponse {success, message, data[]} */
export async function getSubscriptionPlans(): Promise<SubscriptionPlan[]> {
  const res = await api.get('subscription/get_plans.php')
  const body = res.data as { success: boolean; message?: string; data?: SubscriptionPlan[] }
  if (body.success === false) throw new Error(body.message ?? 'Failed to load plans')
  return body.data ?? []
}

/** subscription/get_user_subscription.php → UserSubscriptionResponse {success, message, data} */
export async function getUserSubscription(): Promise<UserSubscriptionData> {
  const res = await api.get('subscription/get_user_subscription.php')
  const body = res.data as { success: boolean; message?: string; data?: UserSubscriptionData }
  return body.data ?? { hasSubscription: false }
}

/** subscription/create_subscription.php — called after Razorpay checkout in the app */
export async function createSubscription(input: CreateSubscriptionRequest): Promise<{
  subscriptionId: number
  planName: string
  startDate: string
  endDate: string
  amountPaid: number
}> {
  const res = await api.post('subscription/create_subscription.php', {
    paymentMethod: 'razorpay',
    ...input,
  })
  const body = res.data as { success: boolean; message?: string; data?: { subscriptionId: number; planName: string; startDate: string; endDate: string; amountPaid: number } }
  if (body.success === false || !body.data) throw new Error(body.message ?? 'Subscription creation failed')
  return body.data
}
