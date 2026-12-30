package com.eventura.app.data.models.review

data class ReviewRequest(
    val booking_type: String,  // "service" or "package"
    val booking_id: Int,
    val user_id: Int,
    val vendor_id: Int?,
    val rating: Int,
    val comment: String?
)