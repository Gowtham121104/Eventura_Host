package com.eventura.app.data.models.client

import java.util.Date

enum class NotificationType {
    NEW_BOOKING,
    BOOKING_CONFIRMATION,
    BOOKING_CONFIRMED,
    BOOKING_REJECTED,
    BOOKING_CANCELLED,
    BOOKING_UPDATE,
    EVENT_REMINDER,
    PAYMENT_CONFIRMATION,
    PAYMENT_REMINDER,
    VENDOR_ASSIGNMENT,
    MESSAGE_ORGANIZER,
    MESSAGE_VENDOR,
    REVIEW_REQUEST,
    SPECIAL_OFFER,
    NEW_PACKAGE,
    REFUND,
    EVENT_CANCELLED,
    SYSTEM
}

enum class NotificationPriority {
    URGENT,      // Red - Immediate action required
    IMPORTANT,   // Yellow - Needs attention soon
    NORMAL,      // Blue - General updates
    LOW          // Gray - Promotional/Info
}

data class ClientNotification(
    val id: String,
    val type: NotificationType,
    val priority: NotificationPriority,
    val title: String,
    val message: String,
    val timestamp: Date,
    val isRead: Boolean = false,
    val actionUrl: String? = null,
    val actionLabel: String? = null,
    val imageUrl: String? = null,
    val relatedEventId: String? = null,
    val relatedBookingId: String? = null
)

enum class NotificationCategory(val displayName: String) {
    ALL("All"),
    EVENTS("Events"),
    PAYMENTS("Payments"),
    MESSAGES("Messages"),
    OFFERS("Offers")
}