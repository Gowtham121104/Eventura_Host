package com.eventura.app.ui.admin

object SampleData {
    val sampleOverview = OverviewData(
        totalUsers = 1240,
        totalEvents = 328,
        totalVendors = 87,
        revenueMonth = 1240000,
        revenueTrend = listOf(100f, 200f, 150f, 300f, 250f, 400f, 500f),
        categoryEarnings = mapOf("Catering" to 40f, "Decor" to 25f, "Music" to 20f, "Photography" to 15f),
        recentActivity = listOf("Vendor X approved", "Event Y booked", "Organizer Z updated event"),
        topOrganizers = listOf("Bright Events" to 24, "Elite Weddings" to 19, "MeetCorp" to 16),
        banners = listOf(
            "https://example.com/images/events/wedding_banner.jpg",
            "https://example.com/images/events/corporate_banner.jpg",
            "https://example.com/images/events/birthday_banner.jpg"
        )
    )
}

data class OverviewData(
    val totalUsers: Int,
    val totalEvents: Int,
    val totalVendors: Int,
    val revenueMonth: Int,
    val revenueTrend: List<Float>,
    val categoryEarnings: Map<String, Float>,
    val recentActivity: List<String>,
    val topOrganizers: List<Pair<String, Int>>,
    val banners: List<String>
)
