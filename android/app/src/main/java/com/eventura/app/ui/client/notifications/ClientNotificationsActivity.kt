package com.eventura.app.ui.client.notifications

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eventura.app.data.models.client.*
import com.eventura.app.ui.client.services.BookingDetailActivity
import com.eventura.app.ui.theme.EventuraTheme
import com.eventura.app.viewmodel.NotificationsViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class ClientNotificationsActivity : ComponentActivity() {

    private val viewModel: NotificationsViewModel by viewModels()

    /**
     * Bumped on every resume except the first, so coming back from a booking's
     * detail screen re-fetches instead of showing the list as it was left.
     */
    private val resumeTrigger = mutableStateOf(0)
    private var firstResume = true

    override fun onResume() {
        super.onResume()
        if (firstResume) {
            firstResume = false
        } else {
            resumeTrigger.value++
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EventuraTheme {
                val notifications by viewModel.notifications.collectAsState()
                val unreadCount by viewModel.unreadCount.collectAsState()
                val isLoading by viewModel.loading.collectAsState()
                val errorMessage by viewModel.error.collectAsState()
                val resumeTick = resumeTrigger.value
                var selectedCategory by remember { mutableStateOf(NotificationCategory.ALL) }

                // Load the signed-in user's REAL notifications, re-requesting
                // whenever the filter chip changes (server-side filtering) or
                // the user navigates back to this screen.
                LaunchedEffect(selectedCategory, resumeTick) {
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
                            this@ClientNotificationsActivity,
                            "All notifications marked as read",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onRetry = { viewModel.load(selectedCategory) }
                )
            }
        }
    }

    /**
     * "View Details" — fetch the booking behind the notification and open the
     * full booking detail screen with real data (event, date, venue, price,
     * status). Non-booking notifications are simply marked as read.
     */
    private fun openNotificationTarget(relatedBookingId: String?) {
        val bookingId = relatedBookingId?.toIntOrNull()
        if (bookingId == null) {
            Toast.makeText(this, "No booking attached to this notification", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.fetchBooking(bookingId) { booking ->
            if (booking == null) {
                Toast.makeText(this, "Booking details are unavailable right now", Toast.LENGTH_SHORT).show()
                return@fetchBooking
            }

            val intent = Intent(this, BookingDetailActivity::class.java).apply {
                putExtra("booking_id", booking.bookingReference)
                putExtra("event_name", booking.eventName ?: booking.packageName ?: booking.serviceName ?: "")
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreenWithApi(
    notifications: List<ClientNotification>,
    unreadCount: Int,
    selectedCategory: NotificationCategory,
    isLoading: Boolean,
    errorMessage: String?,
    onBackClick: () -> Unit,
    onCategoryChanged: (NotificationCategory) -> Unit,
    onNotificationClick: (ClientNotification) -> Unit,
    onMarkAllRead: () -> Unit,
    onRetry: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Notifications")
                        if (unreadCount > 0) {
                            Text(
                                "$unreadCount unread",
                                fontSize = 12.sp,
                                color = Color(0xFF6200EE)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (unreadCount > 0) {
                        TextButton(onClick = onMarkAllRead) {
                            Text("Mark all read")
                        }
                    }
                    IconButton(onClick = { /* Settings */ }) {
                        Icon(Icons.Filled.Settings, "Settings")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Category Filter
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(NotificationCategory.values()) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onCategoryChanged(category) },
                        label = {
                            Text(
                                category.displayName,
                                fontWeight = if (selectedCategory == category)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        leadingIcon = if (selectedCategory == category) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF6200EE),
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                }
            }

            HorizontalDivider()

            // Content
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(horizontal = 32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Error,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color.Red
                            )
                            Text(
                                text = "Failed to load notifications",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = errorMessage,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onRetry,
                                modifier = Modifier.fillMaxWidth(0.6f)
                            ) {
                                Text("Try Again")
                            }
                        }
                    }
                }
                notifications.isEmpty() -> {
                    EmptyNotificationsView(category = selectedCategory)
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        val groupedNotifications = notifications.groupBy {
                            getTimeGroup(it.timestamp)
                        }

                        groupedNotifications.forEach { (timeGroup, notificationsList) ->
                            item {
                                Text(
                                    text = timeGroup,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF5F5F5))
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF666666)
                                )
                            }

                            items(notificationsList) { notification ->
                                NotificationItem(
                                    notification = notification,
                                    onClick = { onNotificationClick(notification) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = Color(0xFFEEEEEE)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItem(
    notification: ClientNotification,
    onClick: () -> Unit
) {
    val backgroundColor = if (notification.isRead)
        Color.White else Color(0xFFF5F7FF)

    val priorityColor = when (notification.priority) {
        NotificationPriority.URGENT -> Color(0xFFE53935)
        NotificationPriority.IMPORTANT -> Color(0xFFFFA726)
        NotificationPriority.NORMAL -> Color(0xFF42A5F5)
        NotificationPriority.LOW -> Color(0xFF9E9E9E)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(priorityColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = getNotificationIcon(notification.type),
                contentDescription = null,
                tint = priorityColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notification.title,
                    fontWeight = if (notification.isRead)
                        FontWeight.Normal else FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = getRelativeTime(notification.timestamp),
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
            }

            Text(
                text = notification.message,
                fontSize = 14.sp,
                color = Color(0xFF666666),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (notification.actionLabel != null) {
                Button(
                    onClick = onClick,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .height(36.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = notification.actionLabel,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (!notification.isRead) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6200EE))
            )
        }
    }
}

@Composable
private fun EmptyNotificationsView(category: NotificationCategory) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.NotificationsNone,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color(0xFFBDBDBD)
            )
            Text(
                text = when (category) {
                    NotificationCategory.ALL -> "No notifications yet"
                    else -> "No ${category.displayName.lowercase()} notifications"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF666666)
            )
            Text(
                text = "You're all caught up!",
                fontSize = 14.sp,
                color = Color(0xFF999999)
            )
        }
    }
}

// ==================== HELPER FUNCTIONS ====================

private fun getNotificationIcon(type: NotificationType): ImageVector {
    return when (type) {
        NotificationType.NEW_BOOKING -> Icons.Filled.BookmarkAdded
        NotificationType.BOOKING_CONFIRMATION -> Icons.Filled.CheckCircle
        NotificationType.BOOKING_CONFIRMED -> Icons.Filled.CheckCircle
        NotificationType.BOOKING_REJECTED -> Icons.Filled.Cancel
        NotificationType.BOOKING_CANCELLED -> Icons.Filled.Block
        NotificationType.BOOKING_UPDATE -> Icons.Filled.Update
        NotificationType.EVENT_REMINDER -> Icons.Filled.Event
        NotificationType.PAYMENT_CONFIRMATION -> Icons.Filled.Payment
        NotificationType.PAYMENT_REMINDER -> Icons.Filled.AccountBalanceWallet
        NotificationType.VENDOR_ASSIGNMENT -> Icons.Filled.PersonAdd
        NotificationType.MESSAGE_ORGANIZER -> Icons.Filled.Email
        NotificationType.MESSAGE_VENDOR -> Icons.Filled.Chat
        NotificationType.REVIEW_REQUEST -> Icons.Filled.Star
        NotificationType.SPECIAL_OFFER -> Icons.Filled.LocalOffer
        NotificationType.NEW_PACKAGE -> Icons.Filled.CardGiftcard
        NotificationType.REFUND -> Icons.Filled.Refresh
        NotificationType.EVENT_CANCELLED -> Icons.Filled.Cancel
        NotificationType.SYSTEM -> Icons.Filled.Info
    }
}

private fun getRelativeTime(timestamp: Date): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp.time

    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
        diff < TimeUnit.HOURS.toMillis(1) -> {
            val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
            "$minutes min ago"
        }
        diff < TimeUnit.DAYS.toMillis(1) -> {
            val hours = TimeUnit.MILLISECONDS.toHours(diff)
            "$hours hour${if (hours > 1) "s" else ""} ago"
        }
        diff < TimeUnit.DAYS.toMillis(7) -> {
            val days = TimeUnit.MILLISECONDS.toDays(diff)
            "$days day${if (days > 1) "s" else ""} ago"
        }
        else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(timestamp)
    }
}

private fun getTimeGroup(timestamp: Date): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp.time

    return when {
        diff < TimeUnit.DAYS.toMillis(1) -> "Today"
        diff < TimeUnit.DAYS.toMillis(2) -> "Yesterday"
        diff < TimeUnit.DAYS.toMillis(7) -> "This Week"
        else -> "Earlier"
    }
}