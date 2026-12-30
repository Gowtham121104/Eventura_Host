package com.eventura.app.data.models.booking

import com.google.gson.annotations.SerializedName

data class PackageBookingItem(
    val id: Int,

    @SerializedName("booking_reference")
    val booking_reference: String,

    @SerializedName("package_name")
    val package_name: String,

    @SerializedName("event_date")
    val event_date: String,

    @SerializedName("event_time")
    val event_time: String,

    @SerializedName("venue")
    val venue: String,

    @SerializedName("total_amount")
    val total_amount: String,

    @SerializedName("status")
    val status: String
) {
    fun isUpcoming(): Boolean {
        return status.equals("pending", true) ||
                status.equals("confirmed", true)
    }

    fun isCompleted(): Boolean {
        return status.equals("completed", true)
    }
}
