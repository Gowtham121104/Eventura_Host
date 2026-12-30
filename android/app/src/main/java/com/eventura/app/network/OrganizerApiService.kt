package com.eventura.app.network

import com.eventura.app.data.models.organizer.*
import retrofit2.Response
import okhttp3.MultipartBody
import retrofit2.http.*

interface OrganizerApiService {

    /* ================= DASHBOARD ================= */

    @GET("organizer/organizer_api.php?endpoint=get_dashboard_stats")
    suspend fun getDashboardStats(): Response<ApiResponse<DashboardData>>

    // ✅ NEW: Get real-time dashboard statistics
    @GET("get_organizer_dashboard_stats.php")
    suspend fun getRealDashboardStats(): Response<DashboardStatsResponse>


    /* ================= EVENTS ================= */
    @GET("get_organizer_services.php")
    suspend fun getOrganizerServices(): Response<OrganizerServicesResponse>
    @GET("organizer/organizer_api.php?endpoint=get_events")
    suspend fun getEvents(
        @Query("status") status: String? = null,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 10
    ): Response<ApiResponse<PaginatedResponse<OrganizerEvent>>>


    /* ================= PACKAGES ================= */
    @POST("create_service.php")
    suspend fun createService(@Body request: Map<String, Any>): Response<ServiceResponse>
    @GET("get_organizer_packages.php")
    suspend fun getPackages(
        @Query("organizer_id") organizerId: String? = null,
        @Query("event_type") eventType: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<PackagesResponse>

    @GET("get_package_by_id.php")
    suspend fun getPackageById(
        @Query("package_id") packageId: Int
    ): Response<ApiResponse<OrganizerPackage>>


    @POST("update_package.php")
    suspend fun updatePackage(
        @Body packageData: OrganizerPackage
    ): Response<ApiResponse<Unit>>

    // Add this to the OrganizerApiService interface
    @POST("change_password.php")
    suspend fun changePassword(@Body request: Map<String, String>): Response<ApiResponse<Unit>>


    /* ================= SERVICES ================= */

    @GET("get_services.php")
    suspend fun getServices(): Response<ApiResponse<List<OrganizerService>>>

    @GET("get_service_by_id.php")
    suspend fun getServiceById(
        @Query("service_id") serviceId: Int
    ): Response<ApiResponse<OrganizerService>>

    @POST("update_service.php")
    suspend fun updateService(
        @Body serviceData: UpdateServiceRequest
    ): Response<ApiResponse<Unit>>

    @POST("update_service.php")
    suspend fun toggleServiceStatus(
        @Body request: ToggleServiceStatusRequest
    ): Response<ApiResponse<Unit>>


    /* ================= BOOKINGS ================= */

    @GET("organizer/organizer_api.php?endpoint=get_booking_requests")
    suspend fun getBookingRequests(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 10
    ): Response<ApiResponse<PaginatedResponse<BookingRequest>>>


    /* ================= PROFILE ================= */

    // ✅ Get organizer profile from users table
    @GET("get_organizer_profile.php")
    suspend fun getOrganizerProfile(): Response<OrganizerProfileResponse>

    // ✅ Update organizer profile in users table
    @POST("update_organizer_profile.php")
    suspend fun updateOrganizerProfile(
        @Body request: UpdateOrganizerProfileRequest
    ): Response<UpdateOrganizerProfileResponse>

    // Update profile image
    @Multipart
    @POST("upload_profile_image.php")
    suspend fun updateProfileImage(
        @Part image: MultipartBody.Part
    ): Response<ApiResponse<ProfileImageUploadData>>
}


// ==================== DATA MODELS ====================

data class DashboardData(
    val stats: DashboardStats,
    val upcoming_events: List<UpcomingEvent>,
    val recent_bookings: List<RecentBooking>,
    val revenue_by_month: List<MonthlyRevenue>
)

data class DashboardStats(
    val total_events: Int,
    val upcoming_events: Int,
    val completed_events: Int,
    val total_booking_requests: Int,
    val pending_requests: Int,
    val total_revenue: Double,
    val pending_payments: Double,
    val total_team_members: Int,
    val average_rating: Double?,
    val total_reviews: Int
)

data class UpcomingEvent(
    val id: String,
    val title: String,
    val category: String,
    val event_date: String,
    val expected_guests: Int,
    val venue_name: String?,
    val cover_image: String?
)

data class RecentBooking(
    val id: String,
    val client_name: String,
    val event_type: String,
    val event_date: String?,
    val status: String,
    val priority: String,
    val created_at: String
)

data class MonthlyRevenue(
    val month: String,
    val revenue: Double
)

data class PaginatedResponse<T>(
    val data: List<T>,
    val pagination: PaginationInfo
)

data class PaginationInfo(
    val current_page: Int,
    val per_page: Int,
    val total: Int,
    val total_pages: Int,
    val has_more: Boolean? = null
)

data class PackagesResponse(
    val success: Boolean,
    val message: String,
    val data: List<OrganizerPackage>,
    val pagination: PackagePagination
)

data class PackagePagination(
    val current_page: Int,
    val per_page: Int,
    val total: Int,
    val total_pages: Int,
    val has_more: Boolean
)

// ✅ PROFILE DATA MODELS - Updated to match backend response
data class OrganizerProfileResponse(
    val success: Boolean,
    val message: String? = null,
    val data: OrganizerProfileData
)

data class OrganizerProfileData(
    val id: Int,
    val businessName: String,
    val logoUrl: String?,
    val description: String?,
    val email: String,
    val phone: String,
    val website: String?,
    val address: String?,
    val city: String?,
    val state: String?,
    val country: String?,
    val zipCode: String?,
    val averageRating: Double?,
    val totalReviews: Int,
    val establishedYear: Int?,
    val teamSize: Int?,
    val coverImageUrl: String?,
    val createdAt: String,
    val updatedAt: String
)

data class UpdateOrganizerProfileRequest(
    val businessName: String,
    val email: String,
    val phone: String,
    val description: String? = null,
    val address: String? = null,
    val city: String? = null,
    val state: String? = null,
    val country: String? = null,
    val zipCode: String? = null,
    val website: String? = null,
    val establishedYear: Int? = null,
    val teamSize: Int? = null
)

data class UpdateOrganizerProfileResponse(
    val success: Boolean,
    val message: String,
    val data: OrganizerProfileData?
)

data class ProfileImageUploadData(
    val imageUrl: String
)

// ✅ NEW: Real-time Dashboard Statistics Models
data class DashboardStatsResponse(
    val success: Boolean,
    val message: String,
    val data: DashboardStatsData
)

data class DashboardStatsData(
    val activeTasksToday: Int,
    val eventsThisWeek: Int,
    val totalEvents: Int,
    val totalBookings: Int,
    val activeBookings: Int,
    val pendingBookings: Int,
    val totalServices: Int,
    val completedBookings: Int,
    val totalRevenue: Double,
    val monthRevenue: Double
)