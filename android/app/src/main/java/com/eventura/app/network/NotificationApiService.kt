package com.eventura.app.network

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

/**
 * Notification API Service (Retrofit-based)
 * Modern replacement for NotificationApiService_OLD
 */
interface NotificationApiService {

    /**
     * Get user notifications with optional category filter
     * GET /api/notifications/get_notifications.php
     */
    @GET("notifications/get_notifications.php")
    suspend fun getNotifications(
        @Query("user_id") userId: Int,
        @Query("category") category: String? = null,
        @Query("is_read") isRead: Boolean? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<NotificationListResponse>

    /**
     * Mark single notification as read
     * POST /api/notifications/mark_notification_read.php
     */
    @POST("notifications/mark_notification_read.php")
    suspend fun markAsRead(
        @Body request: MarkReadRequest
    ): Response<NotificationActionResponse>

    /**
     * Mark all notifications as read
     * POST /api/notifications/mark_all_read.php
     */
    @POST("notifications/mark_all_read.php")
    suspend fun markAllAsRead(
        @Body request: Map<String, Int>
    ): Response<NotificationActionResponse>
}

// ==================== REQUEST/RESPONSE MODELS ====================

data class MarkReadRequest(
    @SerializedName("notification_id")
    val notificationId: String,

    @SerializedName("user_id")
    val userId: Int
)

data class NotificationListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("notifications")
    val notifications: List<NotificationItem>,

    @SerializedName("unread_count")
    val unreadCount: Int = 0
)

data class NotificationActionResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String
)

data class NotificationItem(
    @SerializedName("id")
    val id: String,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("booking_id")
    val bookingId: Int? = null,

    @SerializedName("type")
    val type: String,

    @SerializedName("title")
    val title: String,

    @SerializedName("message")
    val message: String,

    @SerializedName("priority")
    val priority: String = "NORMAL",

    @SerializedName("is_read")
    val isRead: Boolean,

    @SerializedName("timestamp")
    val timestamp: String,

    @SerializedName("action_url")
    val actionUrl: String? = null,

    @SerializedName("action_label")
    val actionLabel: String? = null,

    @SerializedName("image_url")
    val imageUrl: String? = null,

    @SerializedName("related_event_id")
    val relatedEventId: String? = null,

    @SerializedName("related_booking_id")
    val relatedBookingId: String? = null
)