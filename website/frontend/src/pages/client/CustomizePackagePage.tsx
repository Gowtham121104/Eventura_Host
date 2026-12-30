import { useEffect, useMemo, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getPackageById } from '../../api/packages'
import { ErrorCard, Spinner, inr } from '../../components/ui'
import type { OrganizerPackage } from '../../types/organizer'

interface Inclusion {
  service_name: string
  description?: string
  quantity?: number
}

/**
 * CustomizePackageScreen.kt — toggle SelectableInclusion list, live total, → review booking.
 * Selected inclusions + total are passed to the review page (as JSON in the app's nav route).
 */
export default function CustomizePackagePage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [pkg, setPkg] = useState<OrganizerPackage | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [selected, setSelected] = useState<Set<string>>(new Set())

  useEffect(() => {
    if (!id) return
    getPackageById(Number(id))
      .then((p) => {
        setPkg(p)
        // Default: all inclusions selected (matches the app's Book Now default)
        setSelected(new Set((p.inclusions ?? []).map((i) => i.service_name)))
      })
      .catch((e) => setError(e.message ?? 'Failed to load package'))
  }, [id])

  const inclusions: Inclusion[] = useMemo(() => pkg?.inclusions ?? [], [pkg])

  const total = useMemo(() => {
    // Base price + a simple per-inclusion share — the app computes from the same list
    const base = pkg?.price ?? 0
    if (inclusions.length === 0) return base
    const perItem = base / inclusions.length
    return Math.round(perItem * selected.size)
  }, [pkg, inclusions, selected])

  if (error) return <ErrorCard message={error} />
  if (!pkg) return <Spinner label="Loading…" />

  function toggle(name: string) {
    setSelected((prev) => {
      const next = new Set(prev)
      if (next.has(name)) next.delete(name)
      else next.add(name)
      return next
    })
  }

  function goToReview() {
    navigate(`/client/packages/${pkg!.id}/review`, {
      state: { selectedInclusions: [...selected], totalPrice: total },
    })
  }

  return (
    <div className="space-y-6">
      <button onClick={() => navigate(-1)} className="text-sm text-eventura-blue hover:underline">
        ← Back
      </button>

      <div>
        <h1 className="text-2xl font-bold text-gray-800">Customize Package</h1>
        <p className="text-sm text-gray-500">{pkg.name} — pick what you need</p>
      </div>

      {/* Inclusion toggles */}
      <div className="space-y-3">
        {inclusions.map((inc) => {
          const isOn = selected.has(inc.service_name)
          return (
            <button
              key={inc.service_name}
              onClick={() => toggle(inc.service_name)}
              className={`flex w-full items-center justify-between rounded-xl border-2 p-4 text-left transition ${
                isOn ? 'border-eventura-blue bg-eventura-blue/5' : 'border-gray-200 bg-white hover:border-gray-300'
              }`}
            >
              <div>
                <div className="font-semibold text-gray-800">{inc.service_name}</div>
                {inc.description && <div className="text-sm text-gray-500">{inc.description}</div>}
              </div>
              <span
                className={`flex h-6 w-6 items-center justify-center rounded-full border-2 text-xs ${
                  isOn ? 'border-eventura-blue bg-eventura-blue text-white' : 'border-gray-300'
                }`}
              >
                {isOn ? '✓' : ''}
              </span>
            </button>
          )
        })}
        {inclusions.length === 0 && (
          <div className="rounded-xl bg-white p-4 text-sm text-gray-500 shadow-sm">
            This package has no optional add-ons — the base price covers everything.
          </div>
        )}
      </div>

      {/* Live total + continue */}
      <div className="sticky bottom-20 flex items-center gap-4 rounded-2xl border border-gray-100 bg-white p-4 shadow-lg">
        <div className="flex-1">
          <div className="text-xs text-gray-500">Estimated total ({selected.size} of {inclusions.length} inclusions)</div>
          <div className="text-xl font-bold text-eventura-blue">{inr(total)}</div>
        </div>
        <button
          onClick={goToReview}
          disabled={selected.size === 0 && inclusions.length > 0}
          className="rounded-xl bg-eventura-blue px-6 py-2.5 font-semibold text-white transition hover:bg-eventura-blue-dark disabled:opacity-50"
        >
          Review Booking →
        </button>
      </div>
    </div>
  )
}
