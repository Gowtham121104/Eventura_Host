package com.eventura.app.data.models.organizer

import java.util.Date

/**
 * Vendor data model for the event management system
 */
data class Vendor(
    val id: String,
    val businessName: String,
    val category: VendorCategory,
    val profileImageUrl: String,
    val rating: Double,
    val reviewCount: Int,
    val yearsOfExperience: Int,
    val minPrice: Double,
    val maxPrice: Double,
    val availabilityStatus: AvailabilityStatus,
    val eventsCompleted: Int,
    val portfolioImages: List<String>,
    val description: String,
    val specializationKeywords: List<String>,
    val contactPhone: String,
    val contactEmail: String,
    val location: String,
    val tags: List<VendorTag>,
    val isPremium: Boolean = false
)

/**
 * Vendor categories/services
 */
/**
 * Vendor category types
 */
/**
 * Vendor category types
 */
enum class VendorCategory(val displayName: String) {
    VENUE("Venue"),
    CATERING("Catering"),
    PHOTOGRAPHY("Photography"),
    VIDEOGRAPHY("Videography"),
    DECORATION("Decoration"),
    DJ("DJ/Music"),
    ENTERTAINMENT("Entertainment"),
    MAKEUP("Makeup & Beauty"),
    TRANSPORTATION("Transportation"),
    LIGHTING("Lighting"),        // ← ADD THIS
    SECURITY("Security"),          // ← ADD THIS
    OTHER("Other")
}

/**
 * Vendor availability status
 */
enum class AvailabilityStatus {
    AVAILABLE,
    BUSY,
    ON_REQUEST
}

/**
 * Vendor tags for classification
 */
enum class VendorTag {
    PREMIUM,
    BUDGET_FRIENDLY,
    PROFESSIONAL_TEAM,
    HIGHLY_RATED,
    EXPERIENCED
}

/**
 * Vendor assignment to an event
 */
data class VendorAssignment(
    val vendorId: String,
    val eventId: String,
    val assignedDate: Date,
    val notes: String,
    val status: AssignmentStatus
)

/**
 * Assignment status
 */
enum class AssignmentStatus {
    PENDING_CONFIRMATION,
    CONFIRMED,
    REJECTED,
    COMPLETED
}

/**
 * Vendor summary statistics for dashboard
 */
data class VendorStats(
    val totalVendors: Int,
    val availableVendorsToday: Int,
    val vendorsAssignedToUpcomingEvents: Int,
    val vendorsAwaitingConfirmation: Int
)