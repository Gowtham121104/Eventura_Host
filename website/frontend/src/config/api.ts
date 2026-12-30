/**
 * Single place where API URLs are configured.
 * Mirrors RetrofitClient.IP_ADDRESS in the Android app — change IP here only.
 *
 * Web app runs in a browser on the same machine as XAMPP, so we use localhost.
 */
const API_HOST = import.meta.env.VITE_API_HOST ?? 'localhost'
const API_PORT = import.meta.env.VITE_API_PORT ?? '' // empty = port 80

/** Base URL of the PHP backend, e.g. http://localhost/eventura_api/api/ */
export const API_BASE_URL = `http://${API_HOST}${API_PORT ? `:${API_PORT}` : ''}/eventura_api/api/`

/** Base URL used for images returned by the backend (they store absolute paths with 10.0.2.2 or similar) */
export const ASSETS_BASE_URL = `http://${API_HOST}${API_PORT ? `:${API_PORT}` : ''}/eventura_api/`

/** RAG microservice (the Python FastAPI server on port 8000) */
export const RAG_BASE_URL = import.meta.env.VITE_RAG_URL ?? `http://${API_HOST}:8000/`

/** Rewrite an image path from the backend to a locally reachable URL. */
export function resolveImageUrl(path?: string | null): string {
  if (!path) return ''
  if (/^https?:\/\//.test(path)) {
    // Backend sometimes stores emulator/LAN hostnames — point them at localhost
    return path.replace(/^https?:\/\/(10\.0\.2\.2|localhost|127\.0\.0\.1|\d+\.\d+\.\d+\.\d+)(:\d+)?/, `http://${API_HOST}`)
  }
  return `${ASSETS_BASE_URL}${path.replace(/^\//, '')}`
}
