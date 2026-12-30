package com.eventura.app.ui.organizer.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.eventura.app.data.models.client.ClientNotification
import com.eventura.app.data.models.client.NotificationPriority as ClientNotificationPriority
import com.eventura.app.data.models.client.NotificationType as ClientNotificationType
import com.eventura.app.data.models.organizer.*
import com.eventura.app.ui.theme.organizer.OrganizerColors
import com.eventura.app.ui.theme.organizer.OrganizerDimensions
import com.eventura.app.viewmodel.NotificationsViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Notifications Screen - REAL notifications for the signed-in organizer,
 * written by the booking endpoints (new request / confirmed / cancelled).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onNavigateBack: () -> Unit = {},
    onNotificationClick: (OrganizerNotification) -> Unit = {},
    onViewDetails: (OrganizerNotification) -> Unit = {},
    onMarkAllRead: () -> Unit = {},
    onClearAll: () -> Unit = {}
) {
    val viewModel: NotificationsViewModel = hiltViewModel()
    val rawNotifications by viewModel.notifications.collectAsState()
    val isLoading by viewModel.loading.collectAsState()
    val loadError by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    val notifications = remember(rawNotifications) {
        rawNotifications.map { it.toOrganizerNotification() }
    }
    val unreadCount = notifications.count { !it.isRead }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Notifications",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            )
                        )
                        if (unreadCount > 0) {
                            Text(
                                text = "$unreadCount unread",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.Accent
                                )
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = OrganizerColors.TextPrimary
                        )
                    }
                },
                actions = {
                    if (unreadCount > 0) {
                        TextButton(onClick = {
                            viewModel.markAllRead()
                            onMarkAllRead()
                        }) {
                            Text(
                                "Mark all read",
                                color = OrganizerColors.Accent
                            )
                        }
                    }
                    IconButton(onClick = { /* Filter */ }) {
                        Icon(
                            Icons.Filled.FilterList,
                            contentDescription = "Filter",
                            tint = OrganizerColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrganizerColors.SurfaceDark
                )
            )
        }
    ) { paddingValues ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = OrganizerColors.Accent)
                }
            }

            loadError != null -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Couldn't load notifications",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = OrganizerColors.TextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = loadError ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.TextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(onClick = { viewModel.load() }) {
                        Text("Retry", color = OrganizerColors.Accent)
                    }
                }
            }

            notifications.isEmpty() -> {
                EmptyNotificationsState(Modifier.fillMaxSize().padding(paddingValues))
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(OrganizerColors.BackgroundDark)
                        .padding(paddingValues),
                    contentPadding = PaddingValues(OrganizerDimensions.ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(OrganizerDimensions.SpaceSmall)
                ) {
                    items(notifications) { notification ->
                        NotificationCard(
                            notification = notification,
                            onClick = {
                                viewModel.markRead(notification.id)
                                onNotificationClick(notification)
                            },
                            // Booking notifications carry an explicit "View
                            // Details" action, matching the client and admin
                            // inboxes, that opens that booking's full record.
                            onViewDetails = if (notification.relatedEntityType == "booking") {
                                {
                                    viewModel.markRead(notification.id)
                                    onViewDetails(notification)
                                }
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCard(
    notification: OrganizerNotification,
    onClick: () -> Unit,
    onViewDetails: (() -> Unit)? = null
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) 
                OrganizerColors.CardDark 
            else 
                OrganizerColors.CardDark.copy(alpha = 1.2f)
        ),
        shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OrganizerDimensions.CardPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = getNotificationColor(notification.type).copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = getNotificationIcon(notification.type),
                        contentDescription = null,
                        tint = getNotificationColor(notification.type),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            // Content
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.Bold,
                            color = OrganizerColors.TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    
                    if (!notification.isRead) {
                        Surface(
                            modifier = Modifier.size(8.dp),
                            shape = CircleShape,
                            color = OrganizerColors.Accent
                        ) {}
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = OrganizerColors.TextSecondary
                    ),
                    maxLines = 2
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimeAgo(notification.timestamp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = OrganizerColors.TextSecondary
                        )
                    )
                    
                    if (notification.priority == NotificationPriority.HIGH || 
                        notification.priority == NotificationPriority.URGENT) {
                        Surface(
                            color = OrganizerColors.Error.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = notification.priority.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = OrganizerColors.Error,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (onViewDetails != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = onViewDetails,
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "View Details",
                            style = MaterialTheme.typography.labelMedium,
                            color = OrganizerColors.Accent,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = OrganizerColors.Accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyNotificationsState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(OrganizerColors.BackgroundDark)
            .padding(OrganizerDimensions.PaddingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Notifications,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = OrganizerColors.TextSecondary
        )
        
        Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceLarge))
        
        Text(
            text = "No Notifications",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = OrganizerColors.TextPrimary
            )
        )
        
        Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceSmall))
        
        Text(
            text = "You're all caught up!",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = OrganizerColors.TextSecondary
            )
        )
    }
}

fun getNotificationIcon(type: NotificationType) = when (type) {
    NotificationType.NEW_BOOKING -> Icons.Filled.BookmarkAdded
    NotificationType.BOOKING_APPROVED -> Icons.Filled.CheckCircle
    NotificationType.BOOKING_CANCELLED -> Icons.Filled.Cancel
    NotificationType.PAYMENT_RECEIVED -> Icons.Filled.AttachMoney
    NotificationType.PAYMENT_DUE -> Icons.Filled.HourglassEmpty
    NotificationType.EVENT_UPCOMING -> Icons.Filled.Event
    NotificationType.EVENT_REMINDER -> Icons.Filled.Alarm
    NotificationType.NEW_REVIEW -> Icons.Filled.Star
    NotificationType.TEAM_UPDATE -> Icons.Filled.People
    NotificationType.MESSAGE_RECEIVED -> Icons.Filled.Message
    NotificationType.SYSTEM_UPDATE -> Icons.Filled.Info
}

fun getNotificationColor(type: NotificationType) = when (type) {
    NotificationType.NEW_BOOKING -> OrganizerColors.Success
    NotificationType.BOOKING_APPROVED -> OrganizerColors.Success
    NotificationType.BOOKING_CANCELLED -> OrganizerColors.Error
    NotificationType.PAYMENT_RECEIVED -> OrganizerColors.Accent
    NotificationType.PAYMENT_DUE -> OrganizerColors.Warning
    NotificationType.EVENT_UPCOMING -> OrganizerColors.Info
    NotificationType.EVENT_REMINDER -> OrganizerColors.Warning
    NotificationType.NEW_REVIEW -> OrganizerColors.Accent
    NotificationType.TEAM_UPDATE -> OrganizerColors.Info
    NotificationType.MESSAGE_RECEIVED -> OrganizerColors.Primary
    NotificationType.SYSTEM_UPDATE -> OrganizerColors.Info
}

fun formatTimeAgo(date: Date): String {
    val diff = Date().time - date.time
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    
    return when {
        days > 0 -> "${days}d ago"
        hours > 0 -> "${hours}h ago"
        minutes > 0 -> "${minutes}m ago"
        else -> "Just now"
    }
}

/**
 * Map the shared notification model (as returned by the API) onto the
 * organizer's model so the existing card UI can render it.
 */
private fun ClientNotification.toOrganizerNotification(): OrganizerNotification {
    val organizerType = when (type) {
        ClientNotificationType.NEW_BOOKING -> NotificationType.NEW_BOOKING
        ClientNotificationType.BOOKING_CONFIRMATION,
        ClientNotificationType.BOOKING_CONFIRMED -> NotificationType.BOOKING_APPROVED
        ClientNotificationType.BOOKING_REJECTED,
        ClientNotificationType.BOOKING_CANCELLED,
        ClientNotificationType.EVENT_CANCELLED -> NotificationType.BOOKING_CANCELLED
        ClientNotificationType.PAYMENT_CONFIRMATION -> NotificationType.PAYMENT_RECEIVED
        ClientNotificationType.PAYMENT_REMINDER -> NotificationType.PAYMENT_DUE
        ClientNotificationType.EVENT_REMINDER -> NotificationType.EVENT_REMINDER
        ClientNotificationType.REVIEW_REQUEST -> NotificationType.NEW_REVIEW
        ClientNotificationType.MESSAGE_ORGANIZER,
        ClientNotificationType.MESSAGE_VENDOR -> NotificationType.MESSAGE_RECEIVED
        else -> NotificationType.SYSTEM_UPDATE
    }

    val organizerPriority = when (priority) {
        ClientNotificationPriority.URGENT -> NotificationPriority.URGENT
        ClientNotificationPriority.IMPORTANT -> NotificationPriority.HIGH
        ClientNotificationPriority.NORMAL -> NotificationPriority.MEDIUM
        ClientNotificationPriority.LOW -> NotificationPriority.LOW
    }

    return OrganizerNotification(
        id = id,
        type = organizerType,
        title = title,
        message = message,
        relatedEntityId = relatedBookingId,
        relatedEntityType = if (relatedBookingId != null) "booking" else null,
        timestamp = timestamp,
        isRead = isRead,
        actionUrl = actionUrl,
        iconUrl = imageUrl,
        priority = organizerPriority
    )
}
