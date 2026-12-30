package com.eventura.app.network

import com.eventura.app.data.models.client.booking.CreatePackageBookingRequest
import com.eventura.app.data.models.client.booking.CreatePackageBookingResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface PackageBookingApi {

    @POST("create_package_booking.php")
    suspend fun createPackageBooking(
        @Body request: CreatePackageBookingRequest
    ): Response<CreatePackageBookingResponse>
}