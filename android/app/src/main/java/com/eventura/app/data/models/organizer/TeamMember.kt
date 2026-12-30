package com.eventura.app.data.models.organizer

import java.util.Date

/**
 * Team member/vendor profile
 */
data class TeamMember(
    val id: String,
    val name: String,
    val role: ServiceType,
    val email: String,
    val phone: String,
    val profileImageUrl: String,
    val portfolioImageUrls: List<String>,
    val bio: String,
    val rating: Double,
    val totalEventsCompleted: Int,
    val specializations: List<String>,
    val availability: List<AvailabilitySlot>,
    val hourlyRate: Double?,
    val dayRate: Double?,
    val experience: String, // "5 years", "10+ years"
    val skills: List<String>,
    val certifications: List<String>,
    val isActive: Boolean,
    val joinedDate: Date
)

/**
 * Availability slot for team members
 */
data class AvailabilitySlot(
    val date: Date,
    val startTime: String, // "09:00"
    val endTime: String, // "17:00"
    val isAvailable: Boolean,
    val eventId: String? // If booked for an event
)

/**
 * Team role types (extends ServiceType for vendor management)
 */
enum class TeamRole(val displayName: String) {
    ADMIN("Administrator"),
    PROJECT_MANAGER("Project Manager"),
    COORDINATOR("Event Coordinator"),
    PHOTOGRAPHER("Photographer"),
    VIDEOGRAPHER("Videographer"),
    DECORATOR("Decorator"),
    CATERER("Caterer"),
    DJ("DJ/Music"),
    TECHNICIAN("Technical Support"),
    SECURITY("Security"),
    DRIVER("Driver"),
    OTHER("Other")
}
