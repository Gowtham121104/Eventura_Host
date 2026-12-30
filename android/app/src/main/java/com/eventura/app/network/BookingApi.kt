package com.eventura.app.network

import com.eventura.app.data.models.client.booking.CreateBookingRequest
import com.eventura.app.data.models.client.booking.CreateBookingResponse
import com.eventura.app.data.models.client.booking.CreatePackageBookingRequest
import com.eventura.app.data.models.client.booking.CreatePackageBookingResponse
import com.eventura.app.data.models.client.booking.AddVenueRequest
import com.eventura.app.data.models.client.booking.EditVenueRequest
import com.eventura.app.data.models.client.booking.VenueListResponse
import com.eventura.app.data.models.booking.PackageBookingListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface BookingApi {

    @POST("create_booking.php")  // ✅ REMOVED "api/"
    suspend fun createBooking(
        @Body request: CreateBookingRequest
    ): Response<CreateBookingResponse>

    @POST("create_package_booking.php")  // ✅ REMOVED "api/"
    suspend fun createPackageBooking(
        @Body request: CreatePackageBookingRequest
    ): Response<CreatePackageBookingResponse>

    @GET("get_package_bookings.php")  // ✅ REMOVED "api/"
    suspend fun getPackageBookings(): Response<PackageBookingListResponse>

    @GET("get_venues.php")
    suspend fun getVenues(): Response<VenueListResponse>

    @POST("add_venue.php")
    suspend fun addVenue(
        @Body request: AddVenueRequest
    ): Response<Map<String, Any>>

    @POST("edit_venue.php")
    suspend fun editVenue(
        @Body request: EditVenueRequest
    ): Response<Map<String, Any>>

    @POST("delete_venue.php")
    suspend fun deleteVenue(
        @Body request: Map<String, Int>
    ): Response<Map<String, Any>>
}