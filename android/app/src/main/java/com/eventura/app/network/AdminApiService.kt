package com.eventura.app.network

import com.eventura.app.data.models.admin.AdminServicesResponse
import retrofit2.Response
import retrofit2.http.GET

/**
 * Admin-side reads. Kept separate from [OrganizerApiService] because the
 * organizer endpoints are role-gated to organizers, while the admin needs the
 * whole catalog.
 */
interface AdminApiService {

    /**
     * Full, unfiltered service catalog (public endpoint, no ownership gate).
     * `all=1` keeps deactivated rows in the response — the admin must see every
     * service on file, including the ones organizers have switched off.
     */
    @GET("get_services.php?all=1")
    suspend fun getServices(): Response<AdminServicesResponse>
}
