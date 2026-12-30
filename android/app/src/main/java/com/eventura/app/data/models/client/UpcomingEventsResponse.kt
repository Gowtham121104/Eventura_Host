package com.eventura.app.data.models.client

import com.google.gson.annotations.SerializedName

data class UpcomingEventsResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: List<UpcomingEventData>
)

data class UpcomingEventData(
    @SerializedName("id")
    val id: Int,

    @SerializedName("booking_reference")
    val bookingReference: String,

    @SerializedName("event_name")
    val eventName: String?,

    @SerializedName("date")
    val date: String,

    @SerializedName("time")
    val time: String,

    @SerializedName("venue")
    val venue: String,

    @SerializedName("guest_count")
    val guestCount: Int,

    @SerializedName("status")
    val status: String,

    @SerializedName("package_name")
    val packageName: String?,

    @SerializedName("total_amount")
    val totalAmount: Double,

    @SerializedName("final_price")
    val finalPrice: Double
)