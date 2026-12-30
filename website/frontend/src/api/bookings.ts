import { api } from './client'
import type {
  Booking,
  BookingDetailResponse,
  BookingListResponse,
  BookingStats,
  CreatePackageBookingRequest,
  CreateBookingResponse,
  PackageBookingItem,
  Venue,
} from '../types/booking'

/** create_package_booking.php — the confirm step of ReviewBookingScreen */
export async function createPackageBooking(payload: CreatePackageBookingRequest): Promise<CreateBookingResponse> {
  const res = await api.post('create_package_booking.php', payload)
  const body = res.data as CreateBookingResponse
  if (body.success === false) throw new Error(body.message ?? 'Booking failed')
  return body
}

/** get_bookings.php — MyEventsScreen (supports client_id + status filters) */
export async function getClientBookings(params?: {
  client_id?: number
  status?: string
  page?: number
  per_page?: number
}): Promise<BookingListResponse> {
  const res = await api.get('get_bookings.php', { params })
  return res.data as BookingListResponse
}

/** get_booking_details.php?id= — BookingDetailScreen */
export async function getBookingDetails(id: number): Promise<Booking> {
  const res = await api.get('get_booking_details.php', { params: { id } })
  const body = res.data as BookingDetailResponse
  if (!body.data) throw new Error(body.message ?? 'Booking not found')
  return body.data
}

/** cancel_booking.php — MyEventsScreen cancel action */
export async function cancelBooking(bookingId: number, userId: number): Promise<void> {
  const res = await api.post('cancel_booking.php', { booking_id: bookingId, user_id: userId })
  const body = res.data as { success: boolean; message?: string }
  if (body.success === false) throw new Error(body.message ?? 'Cancel failed')
}

/** get_package_bookings.php — RecentBookingsViewModel (note: response key is `bookings`, not `data`) */
export async function getPackageBookings(): Promise<PackageBookingItem[]> {
  const res = await api.get('get_package_bookings.php')
  const body = res.data as { success: boolean; bookings?: PackageBookingItem[] }
  return body.bookings ?? []
}

/** get_venues.php — venue picker in ReviewBookingScreen + organizer venue management */
export async function getVenues(): Promise<Venue[]> {
  const res = await api.get('get_venues.php')
  const body = res.data as { success: boolean; data?: Venue[] }
  return body.data ?? []
}

/** get_booking_stats.php — ProfileScreen stat cards (response key: data) */
export async function getBookingStats(): Promise<BookingStats> {
  const res = await api.get('get_booking_stats.php')
  const body = res.data as { success: boolean; data?: BookingStats }
  return body.data ?? { total_events: 0, upcoming: 0, completed: 0 }
}
