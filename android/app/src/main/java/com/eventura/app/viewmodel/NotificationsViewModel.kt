package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.booking.Booking
import com.eventura.app.data.models.client.ClientNotification
import com.eventura.app.data.models.client.NotificationCategory
import com.eventura.app.network.BookingApprovalApiService
import com.eventura.app.network.NotificationApiService_OLD
import com.eventura.app.utils.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Shared by the client, organizer and admin notification screens.
 *
 * Loads REAL rows from `notifications` (written by the booking endpoints) for
 * the signed-in user, keeps the unread badge in sync, and can fetch full
 * booking details so a tapped notification can open a detail view.
 */
@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val bookingApi: BookingApprovalApiService
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<ClientNotification>>(emptyList())
    val notifications: StateFlow<List<ClientNotification>> = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun load(category: NotificationCategory = NotificationCategory.ALL) {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            _error.value = "Your session has expired. Please sign in again."
            _loading.value = false
            return
        }

        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = NotificationApiService_OLD.getNotifications(
                userId, category, tokenManager.getToken()
            )

            result.fold(
                onSuccess = { (list, unread) ->
                    _notifications.value = list
                    _unreadCount.value = unread
                },
                onFailure = { e ->
                    _error.value = e.message ?: "Failed to load notifications"
                }
            )

            _loading.value = false
        }
    }

    fun markRead(notificationId: String) {
        val existing = _notifications.value.firstOrNull { it.id == notificationId } ?: return
        if (existing.isRead) return

        val userId = tokenManager.getUserId()
        if (userId <= 0) return

        // Optimistic local update so the UI responds immediately.
        _notifications.value = _notifications.value.map {
            if (it.id == notificationId) it.copy(isRead = true) else it
        }
        _unreadCount.value = _notifications.value.count { !it.isRead }

        viewModelScope.launch {
            NotificationApiService_OLD.markAsRead(
                notificationId, userId, tokenManager.getToken()
            )
        }
    }

    fun markAllRead() {
        val userId = tokenManager.getUserId()
        if (userId <= 0) return

        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
        _unreadCount.value = 0

        viewModelScope.launch {
            NotificationApiService_OLD.markAllAsRead(userId, tokenManager.getToken())
        }
    }

    /**
     * Fetch the full booking behind a notification so "View Details" can show
     * real information (event, date, venue, price, status) instead of a stub.
     * Calls [onResult] with null when the booking cannot be loaded.
     */
    fun fetchBooking(bookingId: Int, onResult: (Booking?) -> Unit) {
        viewModelScope.launch {
            try {
                val response = bookingApi.getBookingById(bookingId)
                onResult(if (response.isSuccessful) response.body()?.data else null)
            } catch (e: Exception) {
                onResult(null)
            }
        }
    }
}
