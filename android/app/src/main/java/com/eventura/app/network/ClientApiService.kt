package com.eventura.app.network

import com.eventura.app.data.models.client.ClientDashboardResponse
import retrofit2.Response
import com.eventura.app.data.models.client.BookingStatsResponse
import retrofit2.http.GET
import com.eventura.app.data.models.SpecialOffersResponse
import com.eventura.app.data.models.client.UpcomingEventsResponse

interface ClientApiService {

    @GET("get_booking_stats.php")
    suspend fun getBookingStats(): Response<BookingStatsResponse>

    // ✅ REMOVED @Query("user_id") - token provides user ID
    @GET("api/client/get_dashboard_data.php")
    suspend fun getDashboardData(): Response<ClientDashboardResponse>

    @GET("get_special_offers.php")
    suspend fun getSpecialOffers(): Response<SpecialOffersResponse>

    @GET("get_upcoming_events.php")
    suspend fun getUpcomingEvents(): Response<UpcomingEventsResponse>
}