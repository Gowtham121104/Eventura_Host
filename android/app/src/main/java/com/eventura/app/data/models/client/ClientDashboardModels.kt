package com.eventura.app.data.models.client

data class ClientDashboardData(
    val eventTypes: List<EventType>,
    val services: List<Service>,
    val packages: List<EventPackage>,
    val recentBookings: List<RecentBooking>
)

data class ClientDashboardResponse(
    val success: Boolean,
    val message: String,
    val data: ClientDashboardData
)