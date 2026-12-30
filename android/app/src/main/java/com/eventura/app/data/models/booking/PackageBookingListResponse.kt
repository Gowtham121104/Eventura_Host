package com.eventura.app.data.models.booking

data class PackageBookingListResponse(
    val success: Boolean,
    val bookings: List<PackageBookingItem>
)