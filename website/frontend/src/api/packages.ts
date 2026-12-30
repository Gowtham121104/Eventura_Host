import { api } from './client'
import type { ClientDashboardData, EventPackage, SpecialOffer, EventType, Service, RecentBooking } from '../types/client'
import type { OrganizerPackage, OrganizerPackagesResponse } from '../types/organizer'

/** get_package_by_id.php → ApiResponse<OrganizerPackage> */
export async function getPackageById(packageId: number): Promise<OrganizerPackage> {
  const res = await api.get('get_package_by_id.php', { params: { package_id: packageId } })
  const body = res.data as { success: boolean; message?: string; data?: OrganizerPackage }
  if (body.success === false || !body.data) throw new Error(body.message ?? 'Package not found')
  return body.data
}

/** get_organizer_packages.php → PackagesResponse (public for client browsing) */
export async function getPackages(params?: {
  organizer_id?: number
  event_type?: string
  page?: number
  per_page?: number
}): Promise<OrganizerPackagesResponse> {
  const res = await api.get('get_organizer_packages.php', { params })
  return res.data as OrganizerPackagesResponse
}

/** get_special_offers.php → SpecialOffersResponse {success, data[]} */
export async function getSpecialOffers(): Promise<SpecialOffer[]> {
  const res = await api.get('get_special_offers.php')
  const body = res.data as { success: boolean; data?: SpecialOffer[] }
  return body.data ?? []
}

/**
 * api/client/get_dashboard_data.php — called with the same double-`api` path the app uses.
 * Response: ClientDashboardResponse {success, message, data{eventTypes, services, packages, recentBookings}}
 */
export async function getDashboardData(): Promise<ClientDashboardData> {
  const res = await api.get('api/client/get_dashboard_data.php')
  const body = res.data as { success: boolean; message?: string; data?: Partial<ClientDashboardData> }
  if (body.success === false) throw new Error(body.message ?? 'Failed to load dashboard')
  return {
    eventTypes: (body.data?.eventTypes ?? []) as EventType[],
    services: (body.data?.services ?? []) as Service[],
    packages: (body.data?.packages ?? []) as EventPackage[],
    recentBookings: (body.data?.recentBookings ?? []) as RecentBooking[],
  }
}

/** get_services.php → ApiResponse<List<OrganizerService>> (used for client services tab) */
export async function getAllServices(): Promise<Service[]> {
  const res = await api.get('get_services.php')
  const body = res.data as { success: boolean; data?: Service[] }
  return body.data ?? []
}
