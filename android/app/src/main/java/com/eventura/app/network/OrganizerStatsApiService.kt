package com.eventura.app.data.network

import com.eventura.app.data.models.organizer.OrganizerStats
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

data class StatsResponse(
    val success: Boolean,
    val message: String,
    val data: OrganizerStats
)

interface OrganizerStatsApiService {
    @GET("get_organizer_dashboard_stats.php")  // ✅ FIXED: Correct endpoint
    suspend fun getOrganizerStats(
        @Header("Authorization") token: String
    ): Response<StatsResponse>
}