/** Ports of app/src/main/java/com/eventura/app/data/models/client/*.kt */

/** ClientUser.kt */
export interface ClientUser {
  id: number
  name: string
  email: string
  phone?: string
  user_type: 'client' | 'organizer' | 'admin'
}

/** ClientModels.kt — the UI models used by the dashboard & package screens */
export interface EventType {
  id: string
  name: string
  icon?: string
  image?: string
  description?: string
}

export interface Service {
  id: number
  name: string
  description?: string
  category?: string
  price?: number
  basePrice?: number
  imageUrl?: string | null
  vendorName?: string
}

export interface PackageInclusion {
  service_name: string
  description?: string
  quantity?: number
}

/** Rich client-side package model (EventPackage.kt) */
export interface EventPackage {
  id: number
  name: string
  description?: string
  price: number
  event_type?: string
  category?: string
  rating?: number
  review_count?: number
  image?: string | null
  images?: string[]
  status?: string
  inclusions?: PackageInclusion[]
  max_guests?: number
  duration?: string
  venue?: string
  created_at?: string
  updated_at?: string
}

export interface RecentBooking {
  id: number
  event_name?: string
  package_name?: string
  event_date?: string
  event_time?: string
  venue?: string
  booking_status?: string
  total_price?: number
}

/** SpecialOffer.kt */
export interface SpecialOffer {
  id: number
  title: string
  description?: string
  discount_percentage: number
  valid_from?: string
  valid_until?: string
  image_url?: string | null
  package_id?: number
  package_name?: string
  package_price?: number
  package_image?: string | null
}

/** UpcomingEventsResponse.kt */
export interface UpcomingEventData {
  id: number
  booking_reference?: string
  event_name: string
  date?: string
  time?: string
  venue?: string
  guest_count?: number
  status?: string
  package_name?: string
  total_amount?: number
  final_price?: number
}

/** Notification.kt — 14 NotificationType values in the app; kept as string for flexibility */
export type NotificationCategory = 'ALL' | 'EVENTS' | 'PAYMENTS' | 'MESSAGES' | 'OFFERS'

export interface ClientNotification {
  id: number
  user_id?: number
  title: string
  message: string
  type?: string
  category?: string
  priority?: string
  is_read: number | boolean
  created_at: string
  /** get_notifications.php returns `timestamp`, not `created_at` */
  timestamp?: string
  action_url?: string | null
  action_label?: string | null
  related_booking_id?: number | string | null
  related_event_id?: number | string | null
  image_url?: string | null
}

export interface NotificationListResponse {
  success: boolean
  message?: string
  notifications: ClientNotification[]
  unread_count?: number
}

/** Dashboard response (ClientDashboardModels.kt) */
export interface ClientDashboardData {
  eventTypes: EventType[]
  services: Service[]
  packages: EventPackage[]
  recentBookings: RecentBooking[]
}

/** get_profile.php */
export interface ProfileResponseUser {
  id: number
  name: string
  email: string
  phone?: string
  profile_image?: string | null
}
