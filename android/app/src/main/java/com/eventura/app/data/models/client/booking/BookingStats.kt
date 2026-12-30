package com.eventura.app.data.models.client

import com.google.gson.annotations.SerializedName

data class BookingStatsResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: BookingStats
)

data class BookingStats(
    @SerializedName("total_events")
    val totalEvents: Int = 0,

    @SerializedName("upcoming")
    val upcoming: Int = 0,

    @SerializedName("completed")
    val completed: Int = 0
)