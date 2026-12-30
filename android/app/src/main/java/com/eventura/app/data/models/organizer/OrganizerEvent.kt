package com.eventura.app.data.models.organizer

import java.util.Date

/**
 * Data model representing an event managed by an organizer
 */
data class OrganizerEvent(
    val id: String,
    val title: String,
    val category: EventCategory,
    val description: String,
    val startDate: Date,
    val endDate: Date,
    val venue: String,
    val venueAddress: String,
    val status: EventStatus,
    val budget: Double,
    val clientId: String,
    val clientName: String,
    val clientContact: String,
    val thumbnailImageUrl: String,
    val headerImageUrl: String,
    val assignedTeamMembers: List<String>, // Team member IDs
    val bookedServices: List<BookedService>,
    val notes: String,
    val tasks: List<EventTask>,
    val totalRevenue: Double,
    val paidAmount: Double,
    val remainingAmount: Double,
    val createdAt: Date,
    val updatedAt: Date
)

/**
 * Event categories - Updated with only 5 categories
 */
enum class EventCategory(val displayName: String) {
    WEDDING("Wedding"),
    BIRTHDAY("Birthday"),
    CORPORATE("Corporate Events"),
    PARTY("Private Party"),
    OTHER("Other")
}

/**
 * Event status tracking
 */
enum class EventStatus(val displayName: String, val color: String) {
    UPCOMING("Upcoming", "#4CAF50"),
    ONGOING("Ongoing", "#2196F3"),
    COMPLETED("Completed", "#9E9E9E"),
    CANCELLED("Cancelled", "#F44336"),
    ON_HOLD("On Hold", "#FF9800")
}

/**
 * Booked service for an event
 */
data class BookedService(
    val serviceId: String,
    val serviceName: String,
    val serviceType: ServiceType,
    val vendorId: String,
    val vendorName: String,
    val cost: Double,
    val status: ServiceStatus
)

/**
 * Service types available
 */
enum class ServiceType(val displayName: String) {
    PHOTOGRAPHY("Photography"),
    VIDEOGRAPHY("Videography"),
    CATERING("Catering"),
    DECORATION("Decoration"),
    DJ_MUSIC("DJ/Music"),
    VENUE("Venue"),
    LIGHTING("Lighting"),
    ENTERTAINMENT("Entertainment"),
    TRANSPORTATION("Transportation"),
    SECURITY("Security"),
    OTHER("Other")
}

/**
 * Service booking status
 */
enum class ServiceStatus {
    PENDING,
    CONFIRMED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}

/**
 * Task for an event
 */
data class EventTask(
    val id: String,
    val title: String,
    val description: String,
    val dueDate: Date,
    val assignedTo: String, // Team member ID
    val completed: Boolean,
    val priority: TaskPriority
)

/**
 * Task priority levels
 */
enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}