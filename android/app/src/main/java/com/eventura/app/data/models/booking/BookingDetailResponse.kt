package com.eventura.app.data.models.booking

import com.google.gson.annotations.SerializedName

data class BookingDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: Booking? = null
)