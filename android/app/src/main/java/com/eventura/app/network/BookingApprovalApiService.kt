package com.eventura.app.network

import com.eventura.app.data.models.booking.*
import retrofit2.Response
import retrofit2.http.*

interface BookingApprovalApiService {

    @POST("create_booking.php")
    suspend fun createBookingWithApproval(
        @Body request: BookingRequest
    ): Response<BookingResponse>

    // ✅ REMOVED @Query("user_id") - token provides user ID
    @GET("get_bookings.php")
    suspend fun getClientBookings(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<BookingListResponse>

    @POST("cancel_booking.php")
    suspend fun cancelBooking(
        @Body request: Map<String, Any>
    ): Response<BookingResponse>

    @GET("get_bookings.php")  // ✅ CHANGE FROM get_client_bookings.php
    suspend fun getClientBookings(
        @Query("client_id") clientId: Int? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<BookingListResponse>

    @GET("get_booking_details.php")
    suspend fun getBookingById(
        @Query("id") bookingId: Int
    ): Response<BookingDetailResponse>

    @GET("admin/get_pending_bookings.php")
    suspend fun getPendingBookings(
        @Query("status") status: String = "PENDING",
        @Query("booking_type") bookingType: String? = null,
        @Query("client_id") clientId: Int? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<BookingListResponse>

    @POST("admin/update_booking_status.php")
    suspend fun updateBookingStatus(
        @Body request: BookingApprovalRequest
    ): Response<BookingResponse>
}