package com.eventura.app.data.models.booking

import com.google.gson.annotations.SerializedName

/**
 * Generic API response wrapper for booking operations
 */
data class BookingResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: BookingData? = null
)

data class BookingData(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("booking_id")
    val bookingId: Int? = null,

    @SerializedName("booking_reference")
    val bookingReference: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("new_status")
    val newStatus: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
)