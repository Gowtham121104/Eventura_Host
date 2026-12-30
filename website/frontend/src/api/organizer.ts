import { api, unwrap } from './client'
import type {
  OrganizerStats,
  OrganizerPackage,
  OrganizerPackagesResponse,
  OrganizerService,
  OrganizerServicesResponse,
  OrganizerProfile,
  UpdateOrganizerProfileRequest,
} from '../types/organizer'
import type { Venue, VenueListResponse, Booking } from '../types/booking'

/**
 * Organizer portal API layer.
 * Mirrors OrganizerRepository.kt / OrganizerApiService.kt in the Android app.
 * Every function below was verified live against the seeded organizer on 2026-12-24.
 */

// ---------------------------------------------------------------------------
// Dashboard
// ---------------------------------------------------------------------------

/** get_organizer_dashboard_stats.php */
export async function getOrganizerStats(): Promise<OrganizerStats> {
  const res = await api.get('get_organizer_dashboard_stats.php')
  return unwrap<OrganizerStats>(res)
}

// ---------------------------------------------------------------------------
// Packages
// ---------------------------------------------------------------------------

/** get_organizer_packages.php (also serves the public client browse list) */
export async function getOrganizerPackages(params?: {
  event_type?: string
  page?: number
  per_page?: number
}): Promise<OrganizerPackagesResponse> {
  const res = await api.get('get_organizer_packages.php', { params })
  return res.data as OrganizerPackagesResponse
}

/** get_package_by_id.php */
export async function getPackageDetail(packageId: number): Promise<OrganizerPackage> {
  const res = await api.get('get_package_by_id.php', { params: { package_id: packageId } })
  const body = res.data as { success: boolean; message?: string; data?: OrganizerPackage }
  if (body.success === false || !body.data) throw new Error(body.message ?? 'Package not found')
  return body.data
}

export interface PackageWritePayload {
  id?: number
  name: string
  description?: string
  price: number
  event_type: string
  status?: string
  image?: string
}

/** create_package.php — requires unique name + event_type + price */
export async function createPackage(payload: PackageWritePayload): Promise<unknown> {
  const res = await api.post('create_package.php', payload)
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not create the package')
  return body.data
}

/** update_package.php — requires id */
export async function updatePackage(payload: PackageWritePayload): Promise<unknown> {
  const res = await api.post('update_package.php', payload)
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not update the package')
  return body.data
}

// ---------------------------------------------------------------------------
// Services
// ---------------------------------------------------------------------------

/** get_organizer_services.php */
export async function getOrganizerServices(): Promise<OrganizerService[]> {
  const res = await api.get('get_organizer_services.php')
  const body = res.data as OrganizerServicesResponse
  return body.data ?? []
}

/** get_service_by_id.php */
export async function getServiceDetail(serviceId: number): Promise<OrganizerService> {
  const res = await api.get('get_service_by_id.php', { params: { service_id: serviceId } })
  const body = res.data as { success: boolean; message?: string; data?: OrganizerService }
  if (body.success === false || !body.data) throw new Error(body.message ?? 'Service not found')
  return body.data
}

export interface ServiceWritePayload {
  service_id?: number
  name?: string
  service_name?: string
  description?: string
  category?: string
  base_price?: number
  features?: string[]
  /** router-only toggle; `update_service.php` reads `name`, the router `service_name` */
  is_available?: boolean
}

/** create_service.php */
export async function createService(payload: ServiceWritePayload): Promise<unknown> {
  const res = await api.post('create_service.php', payload)
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not create the service')
  return body.data
}

/** update_service.php — requires service_id (and `name`, which the form always sends) */
export async function updateService(payload: ServiceWritePayload): Promise<unknown> {
  const res = await api.post('update_service.php', payload)
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not update the service')
  return body.data
}

/**
 * Toggle a service's availability.
 * `update_service.php` only writes name/description/category/price, so the
 * `is_available` column is reached through the organizer router instead —
 * that endpoint accepts a partial payload with just service_id + is_available.
 */
export async function setServiceAvailability(serviceId: number, available: boolean): Promise<void> {
  const res = await api.post('organizer/organizer_api.php?endpoint=update_service', {
    service_id: serviceId,
    is_available: available,
  })
  const body = res.data as { success: boolean; message?: string }
  if (body.success === false) throw new Error(body.message ?? 'Could not update the service')
}

/**
 * Delete a service. The standalone file `delete_service.php` does not exist —
 * deletion lives on the organizer router as `delete_service`.
 * ⚠️ `Request::get()` reads `$_GET`, so `service_id` must be a **query param**
 * even though the call is a POST.
 */
export async function deleteService(serviceId: number): Promise<void> {
  const res = await api.post(`organizer/organizer_api.php?endpoint=delete_service&service_id=${serviceId}`)
  const body = res.data as { success: boolean; message?: string }
  if (body.success === false) throw new Error(body.message ?? 'Delete failed')
}

// ---------------------------------------------------------------------------
// Booking requests (approval flow)
// ---------------------------------------------------------------------------

/** admin/get_pending_bookings.php — the organizer approval queue */
export async function getPendingBookings(): Promise<Booking[]> {
  const res = await api.get('admin/get_pending_bookings.php')
  const body = res.data as { success: boolean; message?: string; data?: Booking[] }
  return body.data ?? []
}

/**
 * admin/update_booking_status.php — approve / reject with remarks.
 * Contract (verified): `action` is APPROVE|REJECT (not `status`), remarks are
 * under `remarks`, and a rejection carries `rejection_reason`. Only a booking
 * currently in PENDING can be actioned.
 */
export interface BookingDecision {
  booking_id: number
  action: 'APPROVE' | 'REJECT'
  remarks?: string
  modified_price?: number
  assigned_organizer_id?: number
  rejection_reason?: string
}

export async function updateBookingStatus(decision: BookingDecision): Promise<unknown> {
  const res = await api.post('admin/update_booking_status.php', decision)
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not update the booking')
  return body.data
}

// ---------------------------------------------------------------------------
// Venues
// ---------------------------------------------------------------------------

/** get_venues.php */
export async function getVenues(): Promise<Venue[]> {
  const res = await api.get('get_venues.php')
  const body = res.data as VenueListResponse
  return body.data ?? []
}

export interface VenueWritePayload {
  id?: number
  name: string
  address: string
  city: string
  amount: number
  images?: string[]
}

/** add_venue.php — images are base64 data URLs */
export async function addVenue(payload: VenueWritePayload): Promise<unknown> {
  const res = await api.post('add_venue.php', payload)
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not add the venue')
  return body.data
}

/** edit_venue.php */
export async function editVenue(payload: VenueWritePayload & { id: number }): Promise<unknown> {
  const res = await api.post('edit_venue.php', payload)
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not update the venue')
  return body.data
}

/** delete_venue.php */
export async function deleteVenue(venueId: number): Promise<unknown> {
  const res = await api.post('delete_venue.php', { id: venueId })
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not delete the venue')
  return body.data
}

// ---------------------------------------------------------------------------
// Events (organizer router)
// ---------------------------------------------------------------------------

export interface OrganizerEventRow {
  id: number
  title: string
  description?: string
  category?: string
  event_type?: string
  status?: string
  event_date?: string
  start_time?: string
  end_time?: string
  venue_name?: string
  venue_address?: string
  city?: string
  expected_guests?: number
  budget_min?: number | string
  budget_max?: number | string
  client_name?: string
  client_email?: string
  client_phone?: string
  cover_image?: string | null
}

/** organizer_api.php?endpoint=get_events (router resolves organizer_id from the token) */
export async function getEvents(): Promise<OrganizerEventRow[]> {
  const res = await api.get('organizer/organizer_api.php', { params: { endpoint: 'get_events' } })
  const body = res.data as {
    success: boolean
    data?: { data?: OrganizerEventRow[] } | OrganizerEventRow[]
  }
  const d = body.data
  if (Array.isArray(d)) return d
  return d?.data ?? []
}

/** organizer_api.php?endpoint=get_event_detail */
export async function getEventDetail(eventId: number): Promise<OrganizerEventRow> {
  const res = await api.get('organizer/organizer_api.php', {
    params: { endpoint: 'get_event_detail', event_id: eventId },
  })
  const body = res.data as { success: boolean; message?: string; data?: OrganizerEventRow }
  if (body.success === false || !body.data) throw new Error(body.message ?? 'Event not found')
  return body.data
}

/** organizer_api.php?endpoint=create_event */
export async function createEvent(payload: Record<string, unknown>): Promise<unknown> {
  const res = await api.post('organizer/organizer_api.php?endpoint=create_event', payload)
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not create the event')
  return body.data
}

/** organizer_api.php?endpoint=update_event */
export async function updateEvent(payload: Record<string, unknown>): Promise<unknown> {
  const res = await api.post('organizer/organizer_api.php?endpoint=update_event', payload)
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not update the event')
  return body.data
}

/** organizer_api.php?endpoint=delete_event — `event_id` must be a query param (Request::get reads $_GET) */
export async function deleteEvent(eventId: number): Promise<unknown> {
  const res = await api.post(`organizer/organizer_api.php?endpoint=delete_event&event_id=${eventId}`)
  const body = res.data as { success: boolean; message?: string; data?: unknown }
  if (body.success === false) throw new Error(body.message ?? 'Could not delete the event')
  return body.data
}

// ---------------------------------------------------------------------------
// Profile
// ---------------------------------------------------------------------------

/** get_organizer_profile.php — response envelope is { success, data } */
export async function getOrganizerProfile(): Promise<OrganizerProfile> {
  const res = await api.get('get_organizer_profile.php')
  const body = res.data as { success: boolean; message?: string; data?: OrganizerProfile }
  if (body.success === false || !body.data) throw new Error(body.message ?? 'Profile not found')
  return body.data
}

/** update_organizer_profile.php — form fields sent as JSON */
export async function updateOrganizerProfile(payload: UpdateOrganizerProfileRequest): Promise<OrganizerProfile> {
  const res = await api.post('update_organizer_profile.php', payload)
  const body = res.data as { success: boolean; message?: string; data?: OrganizerProfile }
  if (body.success === false) throw new Error(body.message ?? 'Could not save the profile')
  return body.data ?? (payload as OrganizerProfile)
}
