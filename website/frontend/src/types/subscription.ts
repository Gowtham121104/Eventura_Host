/** Ports of subscription + RAG models (Subscriptionmodels.kt, rag/RagRequest.kt, rag/RagResponse.kt) */

export interface PlanFeature {
  text?: string
  included?: boolean
}

/** Subscriptionmodels.kt — subscription/get_plans.php */
export interface SubscriptionPlan {
  id: number
  name: string
  description?: string
  durationDays?: number
  originalPrice?: number
  discount?: number
  finalPrice?: number
  displayPrice?: string
  savings?: string
  features?: string[] | PlanFeature[]
  isPopular?: boolean
  isBestValue?: boolean
  badge?: string | null
}

export interface UserSubscription {
  id: number
  planId: number
  planName: string
  price?: number
  startDate?: string
  endDate?: string
  status?: string
  autoRenew?: boolean
  daysRemaining?: number
  features?: string[]
}

export interface UserSubscriptionData {
  hasSubscription: boolean
  subscription?: UserSubscription | null
  message?: string
}

export interface CreateSubscriptionRequest {
  planId: number
  paymentId?: string
  orderId?: string
  paymentMethod?: string // default "razorpay"
}

/** rag/RagRequest.kt — POST {RAG}/rag/recommend */
export interface RagRequest {
  query: string
  eventId: string // e.g. "event_wedding"
  /** Omit or send null for "no budget" — the server treats 0 as no budget too. */
  budget?: number | null
  recommendedPackagesOnly?: boolean
  serviceCategory?: string
}

/** rag/RagResponse.kt */
export interface RagPackage {
  /** The server sends string ids ("package_wedding_silver"), not numbers. */
  packageId: string
  name: string
  price: number
  rating?: number
  reviewCount?: number
  recommended?: boolean
  description?: string
  eventId?: string
  imageUrl?: string | null
  inclusions?: { service_name: string; description?: string; quantity?: number }[]
  /** 0..1 semantic relevance; 1.0 = exact match */
  score?: number
  distance?: number
}

export interface RagService {
  serviceId: string
  name: string
  category?: string
  basePrice?: number
  rating?: number
  reviewCount?: number
  vendorIds?: string[]
  description?: string
  imageUrl?: string | null
  duration?: string
  features?: string[]
  score?: number
  distance?: number
}

export interface RagVendor {
  id?: string
  name: string
  category?: string
  description?: string
  rating?: number
  reviewCount?: number
  price?: number
  location?: string
  email?: string
  phone?: string
  experience?: string
  features?: string[]
  score?: number
}

/** Present only when filters were relaxed to avoid an empty result. */
export interface RagNotice {
  eventId?: string
  budget?: number | null
  recommendedOnly?: boolean
  serviceCategory?: string
}

export interface RagResponse {
  eventId: string
  query: string
  packages: RagPackage[]
  services: RagService[]
  /** Human-readable note shown when filters had to be relaxed. */
  notice?: string | null
  relaxed?: boolean
  appliedFilters?: RagNotice
  counts?: { packages: number; services: number }
}

/** POST {RAG}/rag/search — cross-collection search */
export interface RagSearchRequest {
  query: string
  eventId?: string | null
  budget?: number | null
  limit?: number
  includeVendors?: boolean
}

export interface RagSearchResponse {
  query: string
  packages: RagPackage[]
  services: RagService[]
  vendors: RagVendor[]
  notice?: string | null
  counts?: { packages: number; services: number; vendors: number }
}

/** POST {RAG}/rag/chat — conversational assistant */
export interface RagChatRequest {
  message: string
  sessionId?: string | null
  eventId?: string | null
}

export interface RagChatResponse {
  sessionId: string
  intent: string
  reply: string
  packages: RagPackage[]
  services: RagService[]
  vendors: RagVendor[]
  notice?: string | null
  extracted: { budget?: number | null; guests?: number | null; eventId?: string | null }
  suggestions: string[]
}

/** GET {RAG}/rag/events */
export interface RagEventCategory {
  id: string
  name: string
  description?: string
  packageCount: number
}

/** POST {RAG}/rag/suggest */
export interface RagSuggestResponse {
  suggestions: string[]
  eventId?: string | null
}

/** ai_recommendations.php — the app defines it but never calls it; the web app will */
export interface AIRecommendationRequest {
  user_id: number
  conversation_id?: string
  event_type: string
  budget: number
  guest_count?: number
  services?: string[]
  date?: string
}

export interface PackageRecommendation {
  packageDetails: {
    id?: number
    packageId?: number
    name: string
    price?: number
    description?: string
    image?: string
    rating?: number
  }
  score: number
  matchReasons?: string[]
  aiExplanation?: string
}

export interface AIRecommendationResponse {
  success: boolean
  conversation_id?: string
  recommendations?: {
    packages: PackageRecommendation[]
    services: unknown[]
  }
  message?: string
}
