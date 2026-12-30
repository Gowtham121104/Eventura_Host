package com.eventura.app.ui.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.eventura.app.data.models.client.NotificationCategory
import com.eventura.app.ui.client.notifications.NotificationsScreenWithApi
import com.eventura.app.ui.client.services.BookingDetailActivity
import com.eventura.app.ui.theme.EventuraTheme
import com.eventura.app.viewmodel.NotificationsViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * The admin's real notification inbox.
 *
 * Same screen the client uses, fed by the same backend rows (new bookings,
 * approvals, cancellations) for the signed-in admin user. Opened from the bell
 * in [ProfessionalAdminDashboard].
 */
@AndroidEntryPoint
class AdminNotificationsActivity : ComponentActivity() {

    private val viewModel: NotificationsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EventuraTheme {
                val notifications by viewModel.notifications.collectAsState()
                val unreadCount by viewModel.unreadCount.collectAsState()
                val isLoading by viewModel.loading.collectAsState()
                val errorMessage by viewModel.error.collectAsState()
                var selectedCategory by remember { mutableStateOf(NotificationCategory.ALL) }

                LaunchedEffect(selectedCategory) {
                    viewModel.load(selectedCategory)
                }

                NotificationsScreenWithApi(
                    notifications = notifications,
                    unreadCount = unreadCount,
                    selectedCategory = selectedCategory,
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    onBackClick = { finish() },
                    onCategoryChanged = { selectedCategory = it },
                    onNotificationClick = { notification ->
                        viewModel.markRead(notification.id)
                        openNotificationTarget(notification.relatedBookingId)
                    },
                    onMarkAllRead = {
                        viewModel.markAllRead()
                        Toast.makeText(
                            this,
                            "All notifications marked as read",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }
    }

    /**
     * "View Details" — load the booking behind the notification and open the
     * full booking detail screen (event, date, venue, price, status).
     */
    private fun openNotificationTarget(relatedBookingId: String?) {
        val bookingId = relatedBookingId?.toIntOrNull()
        if (bookingId == null) {
            Toast.makeText(this, "No booking attached to this notification", Toast.LENGTH_SHORT)
                .show()
            return
        }

        viewModel.fetchBooking(bookingId) { booking ->
            if (booking == null) {
                Toast.makeText(this, "Booking details are unavailable right now", Toast.LENGTH_SHORT)
                    .show()
                return@fetchBooking
            }

            val intent = Intent(this, BookingDetailActivity::class.java).apply {
                putExtra("booking_id", booking.bookingReference)
                putExtra(
                    "event_name",
                    booking.eventName ?: booking.packageName ?: booking.serviceName ?: ""
                )
                putExtra("event_date", booking.eventDate)
                putExtra("event_time", booking.eventTime)
                putExtra("event_venue", booking.venue)
                putExtra("package_name", booking.packageName ?: booking.serviceName ?: "")
                putExtra("booking_status", booking.status)
                putExtra("total_price", booking.getFinalPrice())
            }
            startActivity(intent)
        }
    }
}
