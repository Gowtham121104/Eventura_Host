/** Ports of app/src/main/java/com/eventura/app/data/models/organizer/*.kt */

/** OrganizerPackage.kt (as consumed by client package screens — includes the richer detail fields) */
export interface OrganizerPackage {
  id: number
  name: string
  description?: string
  price: number
  event_type?: string
  category?: string
  rating?: number
  review_count?: number
  status?: string
  image?: string | null
  images?: string[]
  inclusions?: { service_name: string; description?: string; quantity?: number }[]
  max_guests?: number
  duration?: string
  venue?: string
  created_at?: string
  updated_at?: string
}

export interface OrganizerPackagesResponse {
  success: boolean
  message?: string
  data: OrganizerPackage[]
  pagination?: { current_page: number; per_page: number; total: number; total_pages: number; has_more: boolean }
}

/** OrganizerService.kt */
export interface OrganizerService {
  id: number
  name: string
  description?: string
  category?: string
  basePrice?: number
  base_price?: number
  imageUrl?: string | null
  image_url?: string | null
  isActive?: boolean
  is_active?: boolean
  features?: string[]
  totalBookings?: number
  avgRating?: number
  reviewCount?: number
  createdAt?: string
  updatedAt?: string
}

export interface OrganizerServicesResponse {
  success: boolean
  data: OrganizerService[]
  total?: number
}

/** OrganizerEvent.kt */
export interface OrganizerEvent {
  id: number
  title?: string
  name?: string
  category?: string
  event_type?: string
  status?: string
  date?: string
  event_date?: string
  location?: string
  venue?: string
  budget?: number
  client_name?: string
}

/** OrganizerStats.kt — fields of get_organizer_dashboard_stats.php */
export interface OrganizerStats {
  totalEvents: number
  activeBookings: number
  pendingBookings: number
  totalRevenue: number
  totalServices: number
  monthRevenue: number
  monthBookings: number
  completedBookings: number
  activeTasksToday: number
  eventsThisWeek: number
  totalBookings: number
}

/** OrganizerProfile.kt — get_organizer_profile.php */
export interface OrganizerProfile {
  businessName?: string
  logoUrl?: string | null
  description?: string
  email?: string
  phone?: string
  website?: string
  address?: string
  city?: string
  state?: string
  country?: string
  zipCode?: string
  averageRating?: number
  totalReviews?: number
  establishedYear?: number
  teamSize?: number
  coverImageUrl?: string | null
  createdAt?: string
  updatedAt?: string
}

export interface UpdateOrganizerProfileRequest {
  businessName?: string
  email?: string
  phone?: string
  description?: string
  address?: string
  city?: string
  state?: string
  country?: string
  zipCode?: string
  website?: string
  establishedYear?: number
  teamSize?: number
}

/** TeamMember.kt — model exists in the app; no API (new endpoint planned in Phase 4) */
export interface TeamMember {
  id: number
  name: string
  role?: string
  email?: string
  phone?: string
  avatar?: string | null
}

/** Vendor.kt — model exists in the app; no API (new endpoint planned in Phase 4) */
export interface Vendor {
  id: number
  name: string
  category?: string
  status?: string
  rating?: number
  events?: number
  phone?: string
  email?: string
}

/** Payment.kt — model exists; no API anywhere (new endpoint planned in Phase 4) */
export interface Payment {
  id: number
  amount: number
  status: 'PAID' | 'PENDING' | 'OVERDUE' | string
  method?: string
  date?: string
  client_name?: string
  event_name?: string
  invoice_no?: string
}

/** Communication.kt — Review (submit_review.php exists; listing/reply = Phase 4) */
export interface Review {
  id: number
  booking_id?: number
  user_id?: number
  vendor_id?: number
  user_name?: string
  rating: number
  comment?: string
  reply?: string | null
  created_at?: string
}
