package com.eventura.app.data.models.client

import com.eventura.app.data.models.organizer.EventCategory
import com.eventura.app.data.models.organizer.VendorCategory
import java.util.Date

// Main data models for the client dashboard

data class EventType(
    val id: String,
    val name: String,
    val description: String,
    val category: EventCategory,
    val imageUrl: String,
    val isPrePlanned: Boolean = false,
    val configurableOptions: List<EventOption> = emptyList()
)

data class EventOption(
    val id: String,
    val name: String,
    val type: OptionType
)

enum class OptionType {
    DATE,
    TIME,
    VENUE,
    GUEST_COUNT,
    CUSTOM
}

// UPDATED Service class with bookable features
data class Service(
    val id: String,
    val name: String,
    val description: String,
    val category: VendorCategory,
    val imageUrl: String,
    val basePrice: Double,           // NEW - Starting price
    val rating: Double,              // NEW - Overall rating
    val reviewCount: Int,            // NEW - Number of reviews
    val features: List<String>,      // NEW - What's included
    val duration: String?,           // NEW - e.g., "4 hours", "Full day"
    val vendors: List<ServiceVendor> // UPDATED - Changed from List<Vendor>
)

// OLD Vendor class - Keep for backward compatibility if needed elsewhere
data class Vendor(
    val id: String,
    val name: String,
    val description: String,
    val rating: Double,
    val reviewCount: Int,
    val priceRange: String,
    val imageUrl: String
)

// NEW ServiceVendor class - More detailed vendor information
data class ServiceVendor(
    val id: String,
    val name: String,
    val description: String,
    val email: String,
    val phone: String,
    val rating: Double,
    val reviewCount: Int,
    val price: Double,
    val imageUrl: String,
    val portfolioImages: List<String>,
    val features: List<String>,
    val experience: String,          // e.g., "10+ years"
    val location: String,
    val reviews: List<VendorReview>
)

// NEW VendorReview class
data class VendorReview(
    val id: String,
    val customerName: String,
    val eventType: String,
    val rating: Double,
    val comment: String,
    val date: Date,
    val images: List<String>
)

data class EventPackage(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val rating: Double,
    val reviewCount: Int,
    val eventType: EventCategory,
    val inclusions: List<PackageInclusion>,

    // ADD THESE TWO FIELDS ⬇️
    val vendorId: String = "1",      // Add this
    val vendorName: String = "Dream Events"  // Add this
)

data class PackageInclusion(
    val name: String,
    val description: String,
    val isCustomizable: Boolean
)

data class RecentBooking(
    val id: String,
    val eventType: EventCategory,
    val eventName: String?,
    val date: Date,
    val time: String,
    val venue: String,
    val packageName: String?,
    val keyServices: List<String>,
    val status: BookingStatus,
    val totalPrice: Double
)

enum class BookingStatus {
    UPCOMING,
    COMPLETED,
    CANCELLED
}

data class UserProfile(
    val id: String,
    val name: String?,       // Check if this is String or String?
    val email: String?,      // Check if this is String or String?
    val phoneNumber: String?, // Check if this is String or String?
    val profileImageUrl: String,
    val memberSince: Date?,
    val upcomingEvents: List<UpcomingEvent>,
    val completedEvents: List<CompletedEvent>
)

data class UpcomingEvent(
    val id: String,
    val eventName: String,
    val eventType: EventCategory,
    val date: Date,
    val time: String,
    val venue: String,
    val packageName: String?,
    val status: BookingStatus
)

data class CompletedEvent(
    val id: String,
    val eventName: String,
    val eventType: EventCategory,
    val date: Date,
    val venue: String,
    val packageName: String?,
    val isReviewed: Boolean,
    val rating: Double?
)

// BookingRequest.kt
data class BookingRequest(
    val id: String,
    val serviceId: String,
    val serviceName: String,
    val vendorId: String,
    val vendorName: String,
    val eventDetails: EventDetails,
    val customerInfo: CustomerInfo,
    val specialRequirements: String?,
    val estimatedPrice: Double,
    val bookingDate: Date,
    val status: BookingRequestStatus
)

data class EventDetails(
    val eventType: EventCategory,
    val eventName: String?,
    val eventDate: Date,
    val eventTime: String,
    val duration: String,
    val venue: String,
    val guestCount: Int
)

data class CustomerInfo(
    val name: String,
    val phone: String,
    val email: String,
    val alternatePhone: String?,
    val preferredContactMethod: ContactMethod
)

enum class BookingRequestStatus {
    PENDING, CONFIRMED, REJECTED, CANCELLED
}

enum class ContactMethod {
    PHONE, EMAIL, WHATSAPP
}