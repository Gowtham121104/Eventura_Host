package com.eventura.app.data.models.organizer

import com.google.gson.annotations.SerializedName

data class OrganizerStats(
    // ✅ Match the backend response field names EXACTLY
    @SerializedName("totalEvents")
    val totalEvents: Int = 0,

    @SerializedName("activeBookings")
    val activeBookings: Int = 0,

    @SerializedName("pendingBookings")
    val pendingBookings: Int = 0,

    @SerializedName("totalRevenue")
    val totalRevenue: Double = 0.0,

    @SerializedName("totalServices")
    val totalServices: Int = 0,

    @SerializedName("monthRevenue")
    val monthRevenue: Double = 0.0,

    @SerializedName("monthBookings")
    val monthBookings: Int = 0,

    @SerializedName("completedBookings")
    val completedBookings: Int = 0,

    // Additional fields from backend
    @SerializedName("activeTasksToday")
    val activeTasksToday: Int = 0,

    @SerializedName("eventsThisWeek")
    val eventsThisWeek: Int = 0,

    @SerializedName("totalBookings")
    val totalBookings: Int = 0
)