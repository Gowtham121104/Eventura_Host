package com.eventura.app.data.models.organizer

import java.util.Date

/**
 * Organizer business profile
 */
data class OrganizerProfile(
    val id: String,
    val businessName: String,
    val logoUrl: String,
    val description: String,
    val email: String,
    val phone: String,
    val website: String?,
    val address: String,
    val city: String,
    val state: String,
    val country: String,
    val zipCode: String,
    val serviceCategories: List<EventCategory>,
    val servicesOffered: List<ServiceType>,
    val workingHours: WorkingHours,
    val socialMedia: SocialMedia,
    val businessRegistrationNumber: String?,
    val taxId: String?,
    val bankDetails: BankDetails?,
    val averageRating: Double,
    val totalReviews: Int,
    val establishedYear: Int,
    val teamSize: Int,
    val coverImageUrl: String,
    val galleryImageUrls: List<String>
)

/**
 * Working hours configuration
 */
data class WorkingHours(
    val monday: DaySchedule,
    val tuesday: DaySchedule,
    val wednesday: DaySchedule,
    val thursday: DaySchedule,
    val friday: DaySchedule,
    val saturday: DaySchedule,
    val sunday: DaySchedule
)

/**
 * Daily schedule
 */
data class DaySchedule(
    val isOpen: Boolean,
    val openTime: String, // "09:00"
    val closeTime: String // "18:00"
)

/**
 * Social media links
 */
data class SocialMedia(
    val facebook: String?,
    val instagram: String?,
    val twitter: String?,
    val linkedin: String?,
    val youtube: String?,
    val pinterest: String?
)

/**
 * Bank account details for payments
 */
data class BankDetails(
    val accountHolderName: String,
    val accountNumber: String,
    val bankName: String,
    val ifscCode: String,
    val swiftCode: String?
)

/**
 * Marketing content for events
 */
data class MarketingContent(
    val id: String,
    val eventId: String?,
    val title: String,
    val description: String,
    val mediaUrls: List<String>, // Images/Videos
    val mediaType: MediaType,
    val platform: List<SocialPlatform>,
    val status: ContentStatus,
    val scheduledDate: Date?,
    val publishedDate: Date?,
    val engagement: EngagementMetrics,
    val createdAt: Date
)

/**
 * Media type for marketing content
 */
enum class MediaType {
    IMAGE,
    VIDEO,
    CAROUSEL,
    STORY,
    REEL
}

/**
 * Social platforms
 */
enum class SocialPlatform {
    FACEBOOK,
    INSTAGRAM,
    TWITTER,
    LINKEDIN,
    YOUTUBE,
    WEBSITE
}

/**
 * Content publishing status
 */
enum class ContentStatus {
    DRAFT,
    SCHEDULED,
    PUBLISHED,
    ARCHIVED
}

/**
 * Engagement metrics
 */
data class EngagementMetrics(
    val views: Int,
    val likes: Int,
    val shares: Int,
    val comments: Int,
    val clicks: Int
)

/**
 * Discount/Promotional offer
 */
data class PromotionalOffer(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val discountType: DiscountType,
    val discountValue: Double, // Percentage or amount
    val minOrderValue: Double?,
    val maxDiscountAmount: Double?,
    val validFrom: Date,
    val validUntil: Date,
    val usageLimit: Int,
    val usedCount: Int,
    val applicableEventTypes: List<EventCategory>,
    val isActive: Boolean
)

/**
 * Discount types
 */
enum class DiscountType {
    PERCENTAGE,
    FIXED_AMOUNT,
    FREE_SERVICE
}
