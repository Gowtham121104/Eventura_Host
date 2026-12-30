package com.eventura.app.data.models.organizer

import java.util.Date

/**
 * Data model for booking requests/leads from clients
 */
data class BookingRequest(
    val id: String,
    val clientId: String,
    val clientName: String,
    val clientEmail: String,
    val clientPhone: String,
    val eventType: EventCategory,
    val preferredDate: Date,
    val alternateDate: Date?,
    val estimatedBudget: Double,
    val guestCount: Int,
    val venue: String?,
    val description: String,
    val requiredServices: List<ServiceType>,
    val status: BookingStatus,
    val priority: BookingPriority,
    val createdAt: Date,
    val lastUpdated: Date,
    val notes: String,
    val quotationSent: Boolean,
    val quotationAmount: Double?,
    val assignedTo: String? // Organizer staff ID
)

/**
 * Booking request status
 */
enum class BookingStatus(val displayName: String, val color: String) {
    NEW("New", "#4CAF50"),
    IN_REVIEW("In Review", "#2196F3"),
    QUOTATION_SENT("Quotation Sent", "#FF9800"),
    APPROVED("Approved", "#8BC34A"),
    REJECTED("Rejected", "#F44336"),
    CONVERTED("Converted to Event", "#9C27B0")
}

/**
 * Booking priority level
 */
enum class BookingPriority(val displayName: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    URGENT("Urgent")
}

/**
 * Quotation template
 */
data class Quotation(
    val id: String,
    val bookingRequestId: String,
    val clientName: String,
    val eventType: EventCategory,
    val eventDate: Date,
    val venue: String,
    val items: List<QuotationItem>,
    val subtotal: Double,
    val tax: Double,
    val discount: Double,
    val total: Double,
    val validUntil: Date,
    val termsAndConditions: String,
    val notes: String,
    val createdAt: Date
)

/**
 * Individual item in quotation
 */
data class QuotationItem(
    val serviceType: ServiceType,
    val description: String,
    val quantity: Int,
    val unitPrice: Double,
    val total: Double
)
