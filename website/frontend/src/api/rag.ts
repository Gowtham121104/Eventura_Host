import axios from 'axios'
import { API_BASE_URL, RAG_BASE_URL } from '../config/api'
import type {
  AIRecommendationRequest,
  AIRecommendationResponse,
  RagChatRequest,
  RagChatResponse,
  RagEventCategory,
  RagRequest,
  RagResponse,
  RagSearchRequest,
  RagSearchResponse,
  RagSuggestResponse,
} from '../types/subscription'

/**
 * RAG microservice client — mirrors RagRepository.kt / RagModule.kt.
 * Separate axios instance: different origin (port 8000), no auth header.
 * The server sends CORS headers for any origin, so browser calls are allowed.
 */
const ragClient = axios.create({ baseURL: RAG_BASE_URL, timeout: 60000 })

/** POST /rag/recommend — the endpoint proven working from the emulator */
export async function getRecommendations(req: RagRequest): Promise<RagResponse> {
  const res = await ragClient.post<RagResponse>('rag/recommend', req)
  return res.data
}

/** POST /rag/search — packages + services + vendors in one call */
export async function ragSearch(req: RagSearchRequest): Promise<RagSearchResponse> {
  const res = await ragClient.post<RagSearchResponse>('rag/search', req)
  return res.data
}

/** POST /rag/chat — conversational assistant (keeps sessionId across turns) */
export async function ragChat(req: RagChatRequest): Promise<RagChatResponse> {
  const res = await ragClient.post<RagChatResponse>('rag/chat', req, { timeout: 30000 })
  return res.data
}

/** POST /rag/suggest — ready-made example queries for the search box */
export async function ragSuggest(input: string, eventId?: string | null): Promise<RagSuggestResponse> {
  const res = await ragClient.post<RagSuggestResponse>('rag/suggest', { input, eventId })
  return res.data
}

/** GET /rag/events — event categories with package counts */
export async function getRagEvents(): Promise<RagEventCategory[]> {
  const res = await ragClient.get<{ events: RagEventCategory[] }>('rag/events')
  return res.data.events ?? []
}

/** GET /rag/vendors — vendor directory */
export async function getRagVendors() {
  const res = await ragClient.get<{ vendors: Record<string, unknown>[] }>('rag/vendors')
  return res.data.vendors ?? []
}

/** GET /health — connectivity probe (RagRecommendationViewModel.testConnection) */
export async function testRagConnection(): Promise<boolean> {
  try {
    await ragClient.get('health', { timeout: 5000 })
    return true
  } catch {
    return false
  }
}

/**
 * ai_recommendations.php?endpoint=get_recommendations — the PHP AI endpoint.
 * The app defines it but never calls it (dead code); the web app wires it as the secondary AI path.
 * Note: the app calls it with a stray double-`api` prefix; here we use the correct single path.
 */
export async function getAiRecommendations(req: AIRecommendationRequest): Promise<AIRecommendationResponse> {
  const res = await axios.post<AIRecommendationResponse>(
    `${API_BASE_URL}ai_recommendations.php?endpoint=get_recommendations`,
    req,
    { timeout: 30000 },
  )
  return res.data
}
