import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { createSubscription, getSubscriptionPlans, getUserSubscription } from '../../api/subscription'
import { ErrorCard, Spinner } from '../../components/ui'
import type { SubscriptionPlan, UserSubscriptionData } from '../../types/subscription'

/**
 * Subscriptionscreen.kt (503 lines) — plan cards (badge/popular/best-value), current subscription
 * banner with days remaining, CTA → payment → subscription/create_subscription.php.
 * (The app's screen is dead code targeting a non-existent `payment/{planId}` route — the web app
 * wires it for real, with a simulated Razorpay checkout step.)
 */
export default function SubscriptionPage() {
  const navigate = useNavigate()
  const [plans, setPlans] = useState<SubscriptionPlan[]>([])
  const [current, setCurrent] = useState<UserSubscriptionData | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [paying, setPaying] = useState<SubscriptionPlan | null>(null)
  const [busy, setBusy] = useState(false)
  const [notice, setNotice] = useState<string | null>(null)

  async function load() {
    setLoading(true)
    setError(null)
    try {
      const [p, s] = await Promise.allSettled([getSubscriptionPlans(), getUserSubscription()])
      if (p.status === 'fulfilled') setPlans(p.value)
      else setError('Could not load plans')
      if (s.status === 'fulfilled') setCurrent(s.value)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  async function pay(plan: SubscriptionPlan) {
    setBusy(true)
    try {
      // Simulated Razorpay handoff — the app calls create_subscription.php with razorpay ids
      const paymentId = `pay_${Date.now()}`
      const result = await createSubscription({ planId: plan.id, paymentId, paymentMethod: 'razorpay' })
      setNotice(`✅ Payment successful — ${result.planName} is active until ${result.endDate}.`)
      setPaying(null)
      await load()
    } catch (e) {
      setNotice(e instanceof Error ? e.message : 'Payment failed')
      setPaying(null)
    } finally {
      setBusy(false)
    }
  }

  if (loading) return <Spinner label="Loading plans…" />
  if (error && plans.length === 0) return <ErrorCard message={error} onRetry={load} />

  return (
    <div className="space-y-6">
      <button onClick={() => navigate('/client/profile')} className="text-sm text-eventura-blue hover:underline">
        ← Back
      </button>

      <div className="text-center">
        <h1 className="text-2xl font-bold text-gray-800">Subscriptions</h1>
        <p className="mt-1 text-sm text-gray-500">Unlock premium features for your events</p>
      </div>

      {notice && (
        <div className="rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800">{notice}</div>
      )}

      {/* Current subscription */}
      {current?.hasSubscription && current.subscription && (
        <div className="rounded-2xl bg-gradient-to-r from-eventura-blue to-blue-500 p-5 text-white">
          <div className="text-sm opacity-80">Current plan</div>
          <div className="text-xl font-bold">{current.subscription.planName}</div>
          <div className="mt-1 text-sm opacity-90">
            {current.subscription.daysRemaining ?? 0} days remaining · ends {current.subscription.endDate}
          </div>
        </div>
      )}

      {/* Plans */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        {plans.map((plan) => (
          <div
            key={plan.id}
            className={`relative flex flex-col rounded-2xl border-2 bg-white p-5 shadow-sm ${
              plan.isPopular ? 'border-eventura-gold' : 'border-gray-100'
            }`}
          >
            {(plan.badge || plan.isPopular || plan.isBestValue) && (
              <span className="absolute -top-3 left-1/2 -translate-x-1/2 rounded-full bg-eventura-gold px-3 py-1 text-xs font-bold text-white">
                {plan.badge ?? (plan.isBestValue ? 'BEST VALUE' : 'POPULAR')}
              </span>
            )}
            <h3 className="mt-2 text-center font-bold text-gray-800">{plan.name}</h3>
            <div className="mt-3 text-center">
              <span className="text-3xl font-bold text-eventura-blue">{plan.displayPrice ?? `₹${plan.finalPrice ?? plan.originalPrice}`}</span>
              {plan.durationDays && <span className="text-sm text-gray-500"> / {plan.durationDays} days</span>}
              {plan.originalPrice && plan.finalPrice != null && plan.originalPrice > plan.finalPrice && (
                <div className="text-xs text-gray-400 line-through">₹{plan.originalPrice}</div>
              )}
            </div>
            {plan.description && <p className="mt-2 text-center text-sm text-gray-500">{plan.description}</p>}
            <ul className="mt-4 flex-1 space-y-2 text-sm text-gray-600">
              {(plan.features ?? []).map((f, i) => (
                <li key={i} className="flex gap-2">
                  <span className="text-emerald-500">✓</span>
                  <span>{typeof f === 'string' ? f : f.text}</span>
                </li>
              ))}
            </ul>
            <button
              onClick={() => setPaying(plan)}
              className="mt-5 rounded-xl bg-eventura-blue py-2.5 font-semibold text-white hover:bg-eventura-blue-dark"
            >
              Choose {plan.name}
            </button>
          </div>
        ))}
        {plans.length === 0 && (
          <div className="col-span-full rounded-xl bg-white p-6 text-center text-sm text-gray-500 shadow-sm">
            No subscription plans available yet.
          </div>
        )}
      </div>

      {/* Payment modal (simulated Razorpay) */}
      {paying && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 px-4" onClick={() => !busy && setPaying(null)}>
          <div className="w-full max-w-sm rounded-2xl bg-white p-6" onClick={(e) => e.stopPropagation()}>
            <h3 className="text-lg font-bold text-gray-800">Confirm payment</h3>
            <p className="mt-2 text-sm text-gray-600">
              Pay <strong>{paying.displayPrice ?? `₹${paying.finalPrice ?? paying.originalPrice}`}</strong> for{' '}
              <strong>{paying.name}</strong>
            </p>
            <p className="mt-2 rounded-lg bg-eventura-surface p-3 text-xs text-gray-500">
              You&apos;ll be redirected to our secure payment partner to complete this purchase.
            </p>
            <div className="mt-4 flex gap-2">
              <button
                onClick={() => setPaying(null)}
                disabled={busy}
                className="flex-1 rounded-lg border border-gray-300 py-2.5 text-sm font-semibold text-gray-600"
              >
                Cancel
              </button>
              <button
                onClick={() => pay(paying)}
                disabled={busy}
                className="flex-1 rounded-lg bg-eventura-blue py-2.5 text-sm font-semibold text-white hover:bg-eventura-blue-dark disabled:opacity-50"
              >
                {busy ? 'Processing…' : 'Pay now'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
