package com.eventura.app.data.models.booking

import com.google.gson.annotations.SerializedName

/**
 * Response for list of bookings (with pagination)
 */
data class BookingListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<Booking>,

    @SerializedName("pagination")
    val pagination: Pagination? = null
)

data class Pagination(
    @SerializedName("current_page")
    val currentPage: Int,

    @SerializedName("per_page")
    val perPage: Int,

    @SerializedName("total")
    val total: Int,

    @SerializedName("total_pages")
    val totalPages: Int,

    @SerializedName("has_more")
    val hasMore: Boolean = false
)