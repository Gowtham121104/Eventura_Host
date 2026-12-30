/** Ports of app/src/main/java/com/eventura/app/data/models/booking/*.kt */

export type BookingStatus = 'PENDING' | 'CONFIRMED' | 'REJECTED' | 'CANCELLED' | 'COMPLETED'
export type BookingType = 'EVENT' | 'SERVICE' | 'PACKAGE'

/** models/booking/Booking.kt */
export interface Booking {
  id: number
  booking_reference: string
  booking_type?: BookingType
  client_id?: number
  client_name?: string
  client_email?: string
  client_phone?: string
  vendor_id?: number
  vendor_name?: string
  service_id?: number
  service_name?: string
  package_id?: number
  package_name?: string
  event_type?: string
  event_name?: string
  event_date?: string
  event_time?: string
  duration?: string
  venue?: string
  guest_count?: number
  customer_name?: string
  customer_phone?: string
  customer_email?: string
  total_amount?: number
  /** create_package_booking.php writes this; total_amount stays 0 until admin sets it */
  estimated_price?: number
  modified_price?: number | null
  /** Writers disagree on casing: 'PENDING' (seed/admin) vs 'pending' (create_package_booking.php) */
  status: BookingStatus | 'pending' | 'confirmed' | 'rejected' | 'cancelled' | 'completed'
  admin_remarks?: string
  rejection_reason?: string
  special_requirements?: string
  approved_at?: string | null
  rejected_at?: string | null
  assigned_organizer_id?: number | null
  created_at: string
}

export interface Pagination {
  current_page: number
  per_page: number
  total: number
  total_pages: number
  has_more: boolean
}

export interface BookingListResponse {
  success: boolean
  message?: string
  data: Booking[]
  pagination?: Pagination
}

export interface BookingDetailResponse {
  success: boolean
  message?: string
  data?: Booking | null
}

/** create_package_booking.php / create_booking.php payload (CreatePackageBookingRequest.kt) */
export interface CreatePackageBookingRequest {
  user_id: number
  client_id?: number
  vendor_id?: number
  package_id: number
  package_name: string
  vendor_name?: string
  event_type?: string
  event_name?: string
  event_date?: string
  event_time?: string
  duration?: string
  venue?: string
  guest_count?: number
  customer_name?: string
  customer_phone?: string
  customer_email?: string
  alternate_phone?: string
  preferred_contact_method?: string
  special_requirements?: string
  estimated_price?: number
  venue_name?: string
  venue_address?: string
  venue_city?: string
  venue_type?: string
  number_of_guests?: number
}

export interface CreateBookingResponse {
  success: boolean
  message?: string
  booking_reference?: string
  data?: { id: number; booking_reference: string; status: string; created_at: string }
}

/** models/client/booking/Venue.kt */
export interface Venue {
  id: number
  name: string
  address: string
  city: string
  image_path?: string | null
  amount: number
  images?: string[]
}

export interface VenueListResponse {
  success: boolean
  data: Venue[]
}

export interface AddVenueRequest {
  name: string
  address: string
  city: string
  amount: number
  images?: string[] // base64
}

export interface EditVenueRequest extends AddVenueRequest {
  id: number
  deleted_images?: string[]
  new_images?: string[]
}

/** models/client/booking/BookingStats.kt */
export interface BookingStats {
  total_events: number
  upcoming: number
  completed: number
}

/** PackageBookingItem.kt (get_package_bookings.php) */
export interface PackageBookingItem {
  id: number
  booking_reference: string
  package_name: string
  event_date: string
  event_time: string
  venue: string
  total_amount: number
  status: string
}
