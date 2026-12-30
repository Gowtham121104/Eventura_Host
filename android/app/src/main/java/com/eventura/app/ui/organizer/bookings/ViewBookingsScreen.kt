package com.eventura.app.ui.organizer.bookings

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.eventura.app.config.ImageConfig
import com.eventura.app.ui.theme.organizer.OrganizerColors
import com.eventura.app.ui.theme.organizer.OrganizerDimensions
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * View Bookings Screen - Comprehensive bookings management
 * 
 * Features:
 * - All bookings display with complete details
 * - Advanced filtering (Status, Type, Payment, Date)
 * - Sorting options
 * - Quick actions (Call, WhatsApp, Update, Cancel)
 * - Progress tracking
 * - Alert indicators
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewBookingsScreen(
    onBackPressed: () -> Unit = {},
    onBookingClick: (String) -> Unit = {},
    onCallClient: (String) -> Unit = {},
    onWhatsAppClient: (String) -> Unit = {},
    onUpdateBooking: (String) -> Unit = {},
    onCancelBooking: (String) -> Unit = {},
    onChatClient: (String) -> Unit = {},
    onViewDocuments: (String) -> Unit = {},
    onCreateEvent: () -> Unit = {}
) {
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var selectedTypeFilter by remember { mutableStateOf("All Types") }
    var selectedPaymentFilter by remember { mutableStateOf("All Payments") }
    var sortOption by remember { mutableStateOf("Newest") }
    var showFilterDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    
    val allBookings = remember { getSampleAllBookings() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "View Bookings",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            )
                        )
                        Text(
                            text = "${allBookings.size} total bookings",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.TextSecondary
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = OrganizerColors.TextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSortDialog = true }) {
                        Icon(
                            Icons.Filled.Sort,
                            contentDescription = "Sort",
                            tint = OrganizerColors.Accent
                        )
                    }
                    IconButton(onClick = { showFilterDialog = true }) {
                        Icon(
                            Icons.Filled.FilterList,
                            contentDescription = "Filter",
                            tint = OrganizerColors.Accent
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrganizerColors.SurfaceDark
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateEvent,
                containerColor = OrganizerColors.Accent,
                contentColor = OrganizerColors.BackgroundDark
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create Event")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create Event", fontWeight = FontWeight.Bold)
            }
        }
    ) { paddingValues ->
        if (allBookings.isEmpty()) {
            EmptyBookingsView(onCreateEvent = onCreateEvent)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OrganizerColors.BackgroundDark)
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Filter Chips Row
                item {
                    FilterChipsSection(
                        selectedStatus = selectedStatusFilter,
                        onStatusSelected = { selectedStatusFilter = it }
                    )
                }
                
                // Booking Cards
                items(allBookings) { booking ->
                    ComprehensiveBookingCard(
                        booking = booking,
                        onBookingClick = { onBookingClick(booking.bookingId) },
                        onCall = { onCallClient(booking.clientPhone) },
                        onWhatsApp = { onWhatsAppClient(booking.clientPhone) },
                        onUpdate = { onUpdateBooking(booking.bookingId) },
                        onCancel = { onCancelBooking(booking.bookingId) },
                        onChat = { onChatClient(booking.clientPhone) },
                        onViewDocuments = { onViewDocuments(booking.bookingId) }
                    )
                }
            }
        }
    }
    
    // Sort Dialog
    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            title = { Text("Sort By") },
            text = {
                Column {
                    listOf("Newest", "By Date", "By Budget", "A-Z", "Recently Updated").forEach { option ->
                        TextButton(
                            onClick = {
                                sortOption = option
                                showSortDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(option, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSortDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

/**
 * Comprehensive Booking Card
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComprehensiveBookingCard(
    booking: AllBookingDetails,
    onBookingClick: () -> Unit = {},
    onCall: () -> Unit = {},
    onWhatsApp: () -> Unit = {},
    onUpdate: () -> Unit = {},
    onCancel: () -> Unit = {},
    onChat: () -> Unit = {},
    onViewDocuments: () -> Unit = {}
) {
    Card(
        onClick = onBookingClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column {
            // Header with Booking ID and Status
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                OrganizerColors.Primary.copy(alpha = 0.2f),
                                OrganizerColors.Secondary.copy(alpha = 0.2f)
                            )
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = booking.bookingId,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.Accent
                            )
                        )
                        Text(
                            text = booking.lastActivity,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                    
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BookingStatusTag(status = booking.status)
                        if (booking.hasAlert) {
                            AlertIndicator(alertText = booking.alertMessage)
                        }
                    }
                }
            }
            
            // Main Content
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Client Info Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Client Avatar
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .border(2.dp, OrganizerColors.Accent, CircleShape)
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(booking.clientAvatar),
                                contentDescription = booking.clientName,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                        
                        Column {
                            Text(
                                text = booking.clientName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OrganizerColors.TextPrimary
                                )
                            )
                            Text(
                                text = "Booking created: ${booking.createdDate}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                    
                    // Quick Contact
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(onClick = onCall, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.Call, contentDescription = "Call", tint = OrganizerColors.EventOngoing, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onWhatsApp, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.Chat, contentDescription = "WhatsApp", tint = OrganizerColors.EventUpcoming, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                
                Divider(color = OrganizerColors.TextSecondary.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 2.dp))
                
                // Event Information
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Event Name with Type
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = booking.eventName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        
                        EventTypeTag(eventType = booking.eventType)
                    }
                    
                    // Event Date & Time
                    BookingInfoRow(
                        icon = Icons.Filled.CalendarToday,
                        text = "${formatBookingDetailDate(booking.eventDate)} • ${booking.eventTime}"
                    )
                    
                    // Venue with Map
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BookingInfoRow(
                            icon = Icons.Filled.LocationOn,
                            text = "${booking.venue}, ${booking.city}",
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { /* Open map */ }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Map, contentDescription = "Map", tint = OrganizerColors.Info, modifier = Modifier.size(18.dp))
                        }
                    }
                    
                    // Countdown Timer
                    if (booking.daysUntilEvent > 0) {
                        Surface(
                            color = OrganizerColors.Accent.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = OrganizerColors.Accent)
                                Text(
                                    text = "${booking.daysUntilEvent} days until event",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = OrganizerColors.Accent,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
                
                Divider(color = OrganizerColors.TextSecondary.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 2.dp))
                
                // Services Included
                if (booking.servicesIncluded.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Services Included (${booking.servicesIncluded.size})",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OrganizerColors.TextSecondary,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(booking.servicesIncluded) { service ->
                                ServiceIncludedChip(service)
                            }
                        }
                    }
                }
                
                // Team Members
                if (booking.assignedTeam.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Assigned Team (${booking.assignedTeam.size})",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OrganizerColors.TextSecondary,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(-10.dp)) {
                            items(booking.assignedTeam) { member ->
                                TeamMemberRoundAvatar(member)
                            }
                        }
                    }
                }
                
                // Task Progress
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Task Completion",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OrganizerColors.TextSecondary,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        )
                        Text(
                            text = "${booking.taskProgress}% Complete",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.Accent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    LinearProgressIndicator(
                        progress = { booking.taskProgress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = OrganizerColors.Accent,
                        trackColor = OrganizerColors.TextSecondary.copy(alpha = 0.2f)
                    )
                }
                
                // Payment Summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = OrganizerColors.Primary.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PaymentSummaryItem("Total", "₹${formatBookingAmount(booking.totalCost)}", OrganizerColors.TextPrimary)
                        PaymentSummaryItem("Paid", "₹${formatBookingAmount(booking.paidAmount)}", OrganizerColors.EventUpcoming)
                        PaymentSummaryItem("Pending", "₹${formatBookingAmount(booking.pendingAmount)}", 
                            if (booking.pendingAmount > 0) OrganizerColors.EventOnHold else OrganizerColors.EventUpcoming
                        )
                    }
                }
                
                Divider(color = OrganizerColors.TextSecondary.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))
                
                // Action Buttons Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onUpdate,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OrganizerColors.Info
                        )
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Update", fontSize = 13.sp)
                    }
                    
                    Button(
                        onClick = onChat,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrganizerColors.Accent
                        )
                    ) {
                        Icon(Icons.Filled.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Chat", fontSize = 13.sp, color = OrganizerColors.BackgroundDark)
                    }
                }
                
                // Action Buttons Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onViewDocuments,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OrganizerColors.Secondary
                        )
                    ) {
                        Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Documents", fontSize = 13.sp)
                    }
                    
                    if (booking.status != "Cancelled" && booking.status != "Completed") {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = OrganizerColors.EventCancelled
                            )
                        ) {
                            Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cancel", fontSize = 13.sp)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun BookingStatusTag(status: String) {
    val (bgColor, textColor) = when (status.uppercase()) {
        "CONFIRMED" -> OrganizerColors.EventUpcoming to Color.White
        "IN PROGRESS" -> OrganizerColors.EventOngoing to Color.White
        "COMPLETED" -> OrganizerColors.EventCompleted to Color.White
        "CANCELLED" -> OrganizerColors.EventCancelled to Color.White
        else -> OrganizerColors.TextSecondary to Color.White
    }
    
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AlertIndicator(alertText: String) {
    Surface(
        color = OrganizerColors.EventCancelled.copy(alpha = 0.2f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(12.dp), tint = OrganizerColors.EventCancelled)
            Text(
                text = alertText,
                color = OrganizerColors.EventCancelled,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EventTypeTag(eventType: String) {
    val bgColor = when (eventType.uppercase()) {
        "WEDDING" -> Color(0xFFE91E63)
        "CORPORATE" -> Color(0xFF2196F3)
        "BIRTHDAY" -> Color(0xFFFF9800)
        "CONCERT" -> Color(0xFF9C27B0)
        "FESTIVAL" -> Color(0xFF4CAF50)
        else -> OrganizerColors.Secondary
    }
    
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = eventType,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun BookingInfoRow(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = OrganizerColors.Accent, modifier = Modifier.size(16.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                color = OrganizerColors.TextPrimary
            )
        )
    }
}

@Composable
fun ServiceIncludedChip(service: String) {
    Surface(
        color = OrganizerColors.Secondary.copy(alpha = 0.3f),
        shape = RoundedCornerShape(8.dp),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            brush = Brush.linearGradient(listOf(OrganizerColors.Secondary, OrganizerColors.Secondary))
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(getServiceDisplayIcon(service), contentDescription = null, modifier = Modifier.size(14.dp), tint = OrganizerColors.Accent)
            Text(text = service, fontSize = 12.sp, color = OrganizerColors.TextPrimary, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun TeamMemberRoundAvatar(member: TeamMemberAvatar) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .border(2.dp, OrganizerColors.SurfaceDark, CircleShape)
    ) {
        Image(
            painter = rememberAsyncImagePainter(member.avatarUrl),
            contentDescription = member.name,
            modifier = Modifier.fillMaxSize().clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun PaymentSummaryItem(label: String, amount: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(color = OrganizerColors.TextSecondary, fontSize = 11.sp))
        Text(text = amount, style = MaterialTheme.typography.bodyMedium.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp))
    }
}

@Composable
fun FilterChipsSection(selectedStatus: String, onStatusSelected: (String) -> Unit) {
    val statuses = listOf("All", "Upcoming", "In Progress", "Completed", "Cancelled")
    
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(statuses) { status ->
            FilterChip(
                selected = selectedStatus == status,
                onClick = { onStatusSelected(status) },
                label = {
                    Text(
                        text = status,
                        fontSize = 13.sp,
                        fontWeight = if (selectedStatus == status) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = OrganizerColors.Accent,
                    selectedLabelColor = OrganizerColors.BackgroundDark,
                    containerColor = OrganizerColors.SurfaceDark,
                    labelColor = OrganizerColors.TextSecondary
                )
            )
        }
    }
}

@Composable
fun EmptyBookingsView(onCreateEvent: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrganizerColors.BackgroundDark)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Filled.EventNote, contentDescription = null, modifier = Modifier.size(80.dp), tint = OrganizerColors.TextSecondary.copy(alpha = 0.3f))
            Text(
                text = "No Bookings Found",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = OrganizerColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Waiting for your next event.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextSecondary
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onCreateEvent,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrganizerColors.Accent
                )
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create Event", color = OrganizerColors.BackgroundDark)
            }
        }
    }
}

// Helper Functions
fun formatBookingDetailDate(date: Date): String {
    val format = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
    return format.format(date)
}

fun formatBookingAmount(amount: Double): String {
    return String.format("%,.0f", amount)
}

fun getServiceDisplayIcon(service: String): ImageVector {
    return when (service.uppercase()) {
        "PHOTOGRAPHY" -> Icons.Filled.CameraAlt
        "DJ", "MUSIC" -> Icons.Filled.MusicNote
        "CATERING" -> Icons.Filled.Restaurant
        "DECOR", "DECORATION" -> Icons.Filled.Palette
        "VENUE" -> Icons.Filled.Place
        "LIGHTING" -> Icons.Filled.Lightbulb
        else -> Icons.Filled.CheckCircle
    }
}

// Data Models
data class AllBookingDetails(
    val bookingId: String,
    val status: String,
    val lastActivity: String,
    val hasAlert: Boolean,
    val alertMessage: String,
    val clientName: String,
    val clientPhone: String,
    val clientAvatar: String,
    val createdDate: String,
    val eventName: String,
    val eventType: String,
    val eventDate: Date,
    val eventTime: String,
    val venue: String,
    val city: String,
    val daysUntilEvent: Int,
    val servicesIncluded: List<String>,
    val assignedTeam: List<TeamMemberAvatar>,
    val taskProgress: Int,
    val totalCost: Double,
    val paidAmount: Double,
    val pendingAmount: Double
)

data class TeamMemberAvatar(
    val name: String,
    val avatarUrl: String
)

// Sample Data
fun getSampleAllBookings(): List<AllBookingDetails> {
    val calendar = Calendar.getInstance()
    
    return listOf(
        AllBookingDetails(
            bookingId = "BK-21045",
            status = "In Progress",
            lastActivity = "Team assigned 2 hrs ago",
            hasAlert = true,
            alertMessage = "Payment Due",
            clientName = "Ananya Sharma",
            clientPhone = "+91-9876543230",
            clientAvatar = "https://randomuser.me/api/portraits/women/30.jpg",
            createdDate = "28 Nov 2024",
            eventName = "Sharma Family Wedding",
            eventType = "Wedding",
            eventDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 8) }.time,
            eventTime = "6:00 PM - 11:00 PM",
            venue = "Grand Palace Banquet",
            city = "Mumbai",
            daysUntilEvent = 8,
            servicesIncluded = listOf("Photography", "DJ", "Catering", "Decor", "Lighting"),
            assignedTeam = listOf(
                TeamMemberAvatar("Amit", "https://randomuser.me/api/portraits/men/4.jpg"),
                TeamMemberAvatar("Priya", "https://randomuser.me/api/portraits/women/5.jpg"),
                TeamMemberAvatar("Raj", "https://randomuser.me/api/portraits/men/5.jpg")
            ),
            taskProgress = 70,
            totalCost = 600000.0,
            paidAmount = 300000.0,
            pendingAmount = 300000.0
        ),
        AllBookingDetails(
            bookingId = "BK-21042",
            status = "Confirmed",
            lastActivity = "Booking confirmed 1 day ago",
            hasAlert = false,
            alertMessage = "",
            clientName = "TechCorp India",
            clientPhone = "+91-9876543231",
            clientAvatar = "https://randomuser.me/api/portraits/men/31.jpg",
            createdDate = "25 Nov 2024",
            eventName = "Annual Tech Summit",
            eventType = "Corporate",
            eventDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 15) }.time,
            eventTime = "9:00 AM - 6:00 PM",
            venue = "Business Hub Center",
            city = "Bangalore",
            daysUntilEvent = 15,
            servicesIncluded = listOf("Photography", "Catering", "Venue"),
            assignedTeam = listOf(
                TeamMemberAvatar("Sneha", "https://randomuser.me/api/portraits/women/6.jpg"),
                TeamMemberAvatar("Vikram", "https://randomuser.me/api/portraits/men/6.jpg")
            ),
            taskProgress = 45,
            totalCost = 900000.0,
            paidAmount = 450000.0,
            pendingAmount = 450000.0
        ),
        AllBookingDetails(
            bookingId = "BK-21038",
            status = "Completed",
            lastActivity = "Event completed 3 days ago",
            hasAlert = false,
            alertMessage = "",
            clientName = "Rohit Verma",
            clientPhone = "+91-9876543232",
            clientAvatar = "https://randomuser.me/api/portraits/men/32.jpg",
            createdDate = "15 Nov 2024",
            eventName = "Birthday Celebration",
            eventType = "Birthday",
            eventDate = calendar.apply { add(Calendar.DAY_OF_MONTH, -3) }.time,
            eventTime = "7:00 PM - 11:00 PM",
            venue = "Party Paradise",
            city = "Delhi",
            daysUntilEvent = 0,
            servicesIncluded = listOf("DJ", "Decor", "Catering"),
            assignedTeam = listOf(
                TeamMemberAvatar("Pooja", "https://randomuser.me/api/portraits/women/7.jpg")
            ),
            taskProgress = 100,
            totalCost = 150000.0,
            paidAmount = 150000.0,
            pendingAmount = 0.0
        )
    )
}
