import { getPackages } from '../api/packages'

/**
 * The RAG corpus is a static knowledge base whose package ids are slugs
 * ("package_wedding_silver"), while the booking API uses numeric ids.
 * Resolve a RAG hit to a live, bookable package before navigating, so an AI
 * result never leads to a "not found" screen.
 */

let index: Map<string, number> | null = null
let inflight: Promise<Map<string, number>> | null = null

async function loadIndex(): Promise<Map<string, number>> {
  if (index) return index
  if (!inflight) {
    inflight = getPackages({ per_page: 100 })
      .then((res) => {
        const map = new Map<string, number>()
        for (const p of res.data ?? []) {
          if (p?.name && !map.has(p.name.trim().toLowerCase())) {
            map.set(p.name.trim().toLowerCase(), p.id)
          }
        }
        index = map
        return map
      })
      .catch(() => {
        inflight = null
        return new Map<string, number>()
      })
  }
  return inflight
}

/** Numeric id → itself; slug/name → matched against the live catalogue. */
export async function resolveRagPackageId(pkg: {
  packageId?: string | number | null
  name?: string | null
}): Promise<number | null> {
  const raw = String(pkg.packageId ?? '').trim()
  if (/^\d+$/.test(raw)) return Number(raw)

  const map = await loadIndex()
  const name = (pkg.name ?? '').trim().toLowerCase()
  return name ? (map.get(name) ?? null) : null
}

/** True when the package exists in the bookable catalogue. */
export async function isBookable(pkg: {
  packageId?: string | number | null
  name?: string | null
}): Promise<boolean> {
  return (await resolveRagPackageId(pkg)) !== null
}
