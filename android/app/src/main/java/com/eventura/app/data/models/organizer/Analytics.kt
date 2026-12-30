package com.eventura.app.data.models.organizer

import java.util.Date

/**
 * Analytics data for organizer dashboard
 */
data class OrganizerAnalytics(
    val totalEvents: Int,
    val upcomingEvents: Int,
    val completedEvents: Int,
    val cancelledEvents: Int,
    val activeBookings: Int,
    val pendingBookingRequests: Int,
    val totalRevenue: Double,
    val monthlyRevenue: Double,
    val yearlyRevenue: Double,
    val averageEventRevenue: Double,
    val popularEventTypes: List<EventTypeStats>,
    val popularServices: List<ServiceStats>,
    val averageClientRating: Double,
    val totalClients: Int,
    val repeatClients: Int,
    val bookingsTrend: List<BookingTrendData>,
    val revenueTrend: List<RevenueTrendData>,
    val teamPerformance: List<TeamPerformanceData>
)

/**
 * Statistics for event types
 */
data class EventTypeStats(
    val eventType: EventCategory,
    val count: Int,
    val totalRevenue: Double,
    val percentage: Float
)

/**
 * Statistics for services
 */
data class ServiceStats(
    val serviceType: ServiceType,
    val bookingCount: Int,
    val totalRevenue: Double,
    val percentage: Float
)

/**
 * Booking trend data for charts
 */
data class BookingTrendData(
    val period: String, // "Jan 2024", "Week 1"
    val bookingCount: Int,
    val completedCount: Int,
    val cancelledCount: Int
)

/**
 * Revenue trend data for charts
 */
data class RevenueTrendData(
    val period: String,
    val revenue: Double,
    val target: Double
)

/**
 * Team member performance data
 */
data class TeamPerformanceData(
    val memberId: String,
    val memberName: String,
    val role: ServiceType,
    val eventsCompleted: Int,
    val averageRating: Double,
    val revenueGenerated: Double
)

/**
 * Dashboard statistics summary
 */
data class DashboardStats(
    val upcomingEventsCount: Int,
    val completedEventsCount: Int,
    val activeBookingsCount: Int,
    val pendingRequestsCount: Int,
    val thisMonthRevenue: Double,
    val thisYearRevenue: Double,
    val pendingPayments: Double,
    val newClientsThisMonth: Int,
    val averageRating: Double
)
