import type { ReactNode } from 'react'

export function Spinner({ label = 'Loading…' }: { label?: string }) {
  return (
    <div className="flex flex-col items-center justify-center py-16 text-gray-500">
      <div className="h-10 w-10 animate-spin rounded-full border-4 border-eventura-blue border-t-transparent" />
      <p className="mt-3 text-sm">{label}</p>
    </div>
  )
}

export function ErrorCard({ message, onRetry }: { message: string; onRetry?: () => void }) {
  return (
    <div className="mx-auto max-w-md rounded-xl border border-red-200 bg-red-50 p-6 text-center">
      <div className="text-3xl">⚠️</div>
      <p className="mt-2 text-sm font-medium text-red-700">{message}</p>
      {onRetry && (
        <button
          onClick={onRetry}
          className="mt-4 rounded-lg bg-red-600 px-4 py-2 text-sm font-semibold text-white hover:bg-red-700"
        >
          Retry
        </button>
      )}
    </div>
  )
}

export function EmptyState({ icon = '📭', title, subtitle }: { icon?: string; title: string; subtitle?: string }) {
  return (
    <div className="py-16 text-center">
      <div className="text-5xl">{icon}</div>
      <h3 className="mt-3 font-semibold text-gray-700">{title}</h3>
      {subtitle && <p className="mt-1 text-sm text-gray-500">{subtitle}</p>}
    </div>
  )
}

export function StatCard({ label, value, icon, accent = 'blue' }: { label: string; value: ReactNode; icon?: string; accent?: 'blue' | 'green' | 'amber' | 'purple' }) {
  const accents = {
    blue: 'bg-blue-50 text-blue-700',
    green: 'bg-emerald-50 text-emerald-700',
    amber: 'bg-amber-50 text-amber-700',
    purple: 'bg-purple-50 text-purple-700',
  }
  return (
    <div className="rounded-xl border border-gray-100 bg-white p-4 shadow-sm">
      <div className="flex items-center justify-between">
        <span className="text-sm text-gray-500">{label}</span>
        {icon && <span className={`rounded-lg px-2 py-1 text-sm ${accents[accent]}`}>{icon}</span>}
      </div>
      <div className="mt-2 text-2xl font-bold text-gray-800">{value}</div>
    </div>
  )
}

/** 5-star display — mirrors the rating rows in PackageDetailsScreen */
export function StarRating({ rating = 0, onChange, size = 'text-base' }: { rating: number; onChange?: (n: number) => void; size?: string }) {
  return (
    <span className={`${size} text-amber-400`}>
      {[1, 2, 3, 4, 5].map((n) => (
        <button
          key={n}
          type="button"
          disabled={!onChange}
          onClick={() => onChange?.(n)}
          className={onChange ? 'cursor-pointer hover:scale-110 transition' : 'cursor-default'}
          aria-label={`${n} star`}
        >
          {n <= Math.round(rating) ? '★' : '☆'}
        </button>
      ))}
    </span>
  )
}

export function StatusChip({ status }: { status?: string }) {
  if (!status) return null
  const s = status.toUpperCase()
  const styles: Record<string, string> = {
    PENDING: 'bg-amber-100 text-amber-800',
    CONFIRMED: 'bg-emerald-100 text-emerald-800',
    COMPLETED: 'bg-blue-100 text-blue-800',
    REJECTED: 'bg-red-100 text-red-800',
    CANCELLED: 'bg-gray-200 text-gray-700',
    ACTIVE: 'bg-emerald-100 text-emerald-800',
  }
  return (
    <span className={`inline-block rounded-full px-2.5 py-0.5 text-xs font-semibold ${styles[s] ?? 'bg-gray-100 text-gray-700'}`}>
      {s}
    </span>
  )
}

/** INR formatting — mirrors NumberFormat("en_IN") in the dashboard */
export function inr(n?: number | null): string {
  if (n == null) return '₹0'
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(n)
}
