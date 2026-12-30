package com.eventura.app.data.models.organizer

import java.util.Date

/**
 * Client review/rating for an event
 */
data class Review(
    val id: String,
    val eventId: String,
    val eventTitle: String,
    val clientId: String,
    val clientName: String,
    val clientProfileImageUrl: String,
    val rating: Float, // 1.0 to 5.0
    val reviewText: String,
    val reviewDate: Date,
    val organizerResponse: String?,
    val responseDate: Date?,
    val serviceRatings: Map<ServiceType, Float>, // Individual service ratings
    val wouldRecommend: Boolean,
    val isPublic: Boolean,
    val helpful: Int // Number of people who found it helpful
)

/**
 * Review summary/statistics
 */
data class ReviewSummary(
    val averageRating: Double,
    val totalReviews: Int,
    val ratingDistribution: Map<Int, Int>, // Stars (1-5) to count
    val recentReviews: List<Review>,
    val topRatedServices: List<ServiceType>,
    val recommendationRate: Double // Percentage of clients who would recommend
)

/**
 * Communication/Chat message
 */
data class ChatMessage(
    val id: String,
    val conversationId: String,
    val senderId: String,
    val senderName: String,
    val senderRole: UserRole,
    val message: String,
    val messageType: MessageType,
    val attachmentUrl: String?,
    val timestamp: Date,
    val isRead: Boolean
)

/**
 * Chat conversation
 */
data class Conversation(
    val id: String,
    val eventId: String?,
    val eventTitle: String?,
    val clientId: String,
    val clientName: String,
    val clientProfileImageUrl: String,
    val lastMessage: String,
    val lastMessageTime: Date,
    val unreadCount: Int,
    val messages: List<ChatMessage>
)

/**
 * User role in chat
 */
enum class UserRole {
    CLIENT,
    ORGANIZER,
    TEAM_MEMBER,
    SYSTEM
}

/**
 * Message types
 */
enum class MessageType {
    TEXT,
    IMAGE,
    DOCUMENT,
    CONTRACT,
    INVOICE,
    VOICE,
    SYSTEM_NOTIFICATION
}

/**
 * Notification for organizer
 */
data class OrganizerNotification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val message: String,
    val relatedEntityId: String?, // Event ID, Booking ID, etc.
    val relatedEntityType: String?, // "event", "booking", "payment"
    val timestamp: Date,
    val isRead: Boolean,
    val actionUrl: String?,
    val iconUrl: String?,
    val priority: NotificationPriority
)

/**
 * Notification types
 */
enum class NotificationType(val displayName: String) {
    NEW_BOOKING("New Booking Request"),
    BOOKING_APPROVED("Booking Approved"),
    BOOKING_CANCELLED("Booking Cancelled"),
    PAYMENT_RECEIVED("Payment Received"),
    PAYMENT_DUE("Payment Due"),
    EVENT_UPCOMING("Event Upcoming"),
    EVENT_REMINDER("Event Reminder"),
    NEW_REVIEW("New Review"),
    TEAM_UPDATE("Team Update"),
    MESSAGE_RECEIVED("New Message"),
    SYSTEM_UPDATE("System Update")
}

/**
 * Notification priority
 */
enum class NotificationPriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}
