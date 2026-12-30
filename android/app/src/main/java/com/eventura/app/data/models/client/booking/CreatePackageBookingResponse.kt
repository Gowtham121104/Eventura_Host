package com.eventura.app.data.models.client.booking

import com.google.gson.annotations.SerializedName

data class CreatePackageBookingResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("booking_reference")
    val booking_reference: String? = null,

    @SerializedName("data")
    val data: BookingData? = null
)

data class BookingData(
    @SerializedName("id")
    val id: Int,

    @SerializedName("booking_reference")
    val booking_reference: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("created_at")
    val created_at: String
)