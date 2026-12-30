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
 * Active Bookings Screen - Displays all currently active event bookings
 * 
 * Features:
 * - Comprehensive booking cards with all details
 * - Status-based color coding
 * - Progress tracking
 * - Quick actions (Call, WhatsApp, Update Status)
 * - Payment information
 * - Team and service details
 * - Sorting and filtering
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveBookingsScreen(
    onBackPressed: () -> Unit = {},
    onBookingClick: (String) -> Unit = {},
    onCallClient: (String) -> Unit = {},
    onWhatsAppClient: (String) -> Unit = {},
    onUpdateStatus: (String) -> Unit = {},
    onViewRequests: () -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedSort by remember { mutableStateOf("Date") }
    
    val activeBookings = remember { getSampleActiveBookings() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Active Bookings",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            )
                        )
                        Text(
                            text = "${activeBookings.size} bookings in progress",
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
                    IconButton(onClick = { /* Show filter dialog */ }) {
                        Icon(
                            Icons.Filled.FilterList,
                            contentDescription = "Filter & Sort",
                            tint = OrganizerColors.Accent
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrganizerColors.SurfaceDark
                )
            )
        }
    ) { paddingValues ->
        if (activeBookings.isEmpty()) {
            EmptyBookingsState(onViewRequests = onViewRequests)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OrganizerColors.BackgroundDark)
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Filter chips
                item {
                    BookingFilterChipsRow(
                        selectedFilter = selectedFilter,
                        onFilterSelected = { selectedFilter = it }
                    )
                }
                
                // Booking cards
                items(activeBookings) { booking ->
                    ActiveBookingCard(
                        booking = booking,
                        onBookingClick = { onBookingClick(booking.bookingId) },
                        onCallClient = { onCallClient(booking.clientPhone) },
                        onWhatsAppClient = { onWhatsAppClient(booking.clientPhone) },
                        onUpdateStatus = { onUpdateStatus(booking.bookingId) }
                    )
                }
            }
        }
    }
}

/**
 * Comprehensive Booking Card
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveBookingCard(
    booking: ActiveBooking,
    onBookingClick: () -> Unit = {},
    onCallClient: () -> Unit = {},
    onWhatsAppClient: () -> Unit = {},
    onUpdateStatus: () -> Unit = {}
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
            Row(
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
                
                BookingStatusBadge(status = booking.status)
            }
            
            // Main Content
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Client Information
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Client Avatar
                        Box(
                            modifier = Modifier
                                .size(45.dp)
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
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OrganizerColors.TextPrimary
                                )
                            )
                            Text(
                                text = "Client",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                    
                    // Quick Contact Buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = onCallClient,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Filled.Call,
                                contentDescription = "Call",
                                tint = OrganizerColors.EventOngoing,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onWhatsAppClient,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Filled.Chat,
                                contentDescription = "WhatsApp",
                                tint = OrganizerColors.EventUpcoming,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                
                Divider(
                    color = OrganizerColors.TextSecondary.copy(alpha = 0.2f),
                    modifier = Modifier.padding(vertical = 2.dp)
                )
                
                // Event Information
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Event Title with Type Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = booking.eventName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        
                        Surface(
                            color = getEventTypeColor(booking.eventType),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = booking.eventType,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    // Date & Time
                    BookingDetailRow(
                        icon = Icons.Filled.CalendarToday,
                        text = "${formatBookingDate(booking.eventDate)} • ${booking.startTime} - ${booking.endTime}"
                    )
                    
                    // Venue
                    BookingDetailRow(
                        icon = Icons.Filled.LocationOn,
                        text = "${booking.venue}, ${booking.city}"
                    )
                    
                    // Countdown (if applicable)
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
                                Icon(
                                    Icons.Filled.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = OrganizerColors.Accent
                                )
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
                
                Divider(
                    color = OrganizerColors.TextSecondary.copy(alpha = 0.2f),
                    modifier = Modifier.padding(vertical = 2.dp)
                )
                
                // Services Booked
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Services Booked",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = OrganizerColors.TextSecondary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(booking.services) { service ->
                            ServiceTagChip(service)
                        }
                    }
                }
                
                // Assigned Team Members
                if (booking.teamMembers.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Team Assigned (${booking.teamMembers.size})",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OrganizerColors.TextSecondary,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(-10.dp)
                        ) {
                            items(booking.teamMembers) { member ->
                                TeamMemberCircleAvatar(member)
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
                            text = "Task Progress",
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
                        progress = booking.taskProgress / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = OrganizerColors.Accent,
                        trackColor = OrganizerColors.TextSecondary.copy(alpha = 0.2f)
                    )
                }
                
                Divider(
                    color = OrganizerColors.TextSecondary.copy(alpha = 0.2f),
                    modifier = Modifier.padding(vertical = 2.dp)
                )
                
                // Payment Information
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = OrganizerColors.Primary.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Payment Details",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OrganizerColors.TextPrimary
                                )
                            )
                            if (booking.hasDocuments) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.AttachFile,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = OrganizerColors.Accent
                                    )
                                    Text(
                                        text = "Documents",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = OrganizerColors.Accent,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PaymentDetailColumn("Total", "₹${formatPaymentAmount(booking.totalAmount)}", OrganizerColors.TextPrimary)
                            PaymentDetailColumn("Paid", "₹${formatPaymentAmount(booking.paidAmount)}", OrganizerColors.EventUpcoming)
                            PaymentDetailColumn("Pending", "₹${formatPaymentAmount(booking.pendingAmount)}", 
                                if (booking.pendingAmount > 0) OrganizerColors.EventOnHold else OrganizerColors.EventUpcoming
                            )
                        }
                        
                        if (booking.advancePaymentDate.isNotBlank()) {
                            Text(
                                text = "Advance: ${booking.advancePaymentDate} • ${booking.paymentMode}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
                
                // Booking Phase Timeline (Optional Enhancement)
                if (booking.currentPhase.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = OrganizerColors.Secondary.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.TrendingUp,
                                contentDescription = null,
                                tint = OrganizerColors.Secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Current Phase: ${booking.currentPhase}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
                
                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onUpdateStatus,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OrganizerColors.Accent
                        )
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Update", fontSize = 13.sp)
                    }
                    
                    Button(
                        onClick = onBookingClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrganizerColors.Accent
                        )
                    ) {
                        Text("View Details", fontSize = 13.sp, color = OrganizerColors.BackgroundDark)
                    }
                }
            }
        }
    }
}

@Composable
fun BookingStatusBadge(status: String) {
    val (bgColor, textColor) = when (status.uppercase()) {
        "CONFIRMED" -> OrganizerColors.EventUpcoming to Color.White
        "IN PROGRESS" -> OrganizerColors.EventOngoing to Color.White
        "AWAITING PAYMENT" -> OrganizerColors.EventOnHold to Color.White
        "FINALIZING" -> OrganizerColors.Accent to OrganizerColors.BackgroundDark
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
fun BookingDetailRow(icon: ImageVector, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = OrganizerColors.Accent,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                color = OrganizerColors.TextPrimary
            )
        )
    }
}

@Composable
fun ServiceTagChip(service: String) {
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
            Icon(
                getServiceIcon(service),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = OrganizerColors.Accent
            )
            Text(
                text = service,
                fontSize = 12.sp,
                color = OrganizerColors.TextPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun TeamMemberCircleAvatar(member: TeamMemberInfo) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .border(2.dp, OrganizerColors.SurfaceDark, CircleShape)
    ) {
        Image(
            painter = rememberAsyncImagePainter(member.avatarUrl),
            contentDescription = member.name,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun PaymentDetailColumn(label: String, amount: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = OrganizerColors.TextSecondary,
                fontSize = 11.sp
            )
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        )
    }
}

@Composable
fun BookingFilterChipsRow(selectedFilter: String, onFilterSelected: (String) -> Unit) {
    val filters = listOf("All", "Confirmed", "In Progress", "Awaiting Payment", "Finalizing")
    
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(filters) { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) },
                label = {
                    Text(
                        text = filter,
                        fontSize = 13.sp,
                        fontWeight = if (selectedFilter == filter) FontWeight.Bold else FontWeight.Normal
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
fun EmptyBookingsState(onViewRequests: () -> Unit) {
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
            Icon(
                Icons.Filled.BookmarkBorder,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = OrganizerColors.TextSecondary.copy(alpha = 0.3f)
            )
            Text(
                text = "No Active Bookings",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = OrganizerColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "No active bookings at the moment.\nManage requests or create a new event.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextSecondary
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onViewRequests,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrganizerColors.Accent
                )
            ) {
                Icon(Icons.Filled.List, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Requests", color = OrganizerColors.BackgroundDark)
            }
        }
    }
}

// Helper functions
fun formatBookingDate(date: Date): String {
    val format = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
    return format.format(date)
}

fun formatPaymentAmount(amount: Double): String {
    return String.format("%,.0f", amount)
}

fun getEventTypeColor(eventType: String): Color {
    return when (eventType.uppercase()) {
        "WEDDING" -> Color(0xFFE91E63)
        "CORPORATE" -> Color(0xFF2196F3)
        "BIRTHDAY" -> Color(0xFFFF9800)
        "CONCERT" -> Color(0xFF9C27B0)
        "FESTIVAL" -> Color(0xFF4CAF50)
        else -> OrganizerColors.Secondary
    }
}

fun getServiceIcon(service: String): ImageVector {
    return when (service.uppercase()) {
        "PHOTOGRAPHY" -> Icons.Filled.CameraAlt
        "DJ", "MUSIC" -> Icons.Filled.MusicNote
        "CATERING" -> Icons.Filled.Restaurant
        "DECOR", "DECORATION" -> Icons.Filled.Palette
        "VENUE" -> Icons.Filled.Place
        "LIGHTING" -> Icons.Filled.Lightbulb
        "MAKEUP" -> Icons.Filled.Face
        else -> Icons.Filled.CheckCircle
    }
}

// Data Models
data class ActiveBooking(
    val bookingId: String,
    val status: String,
    val lastActivity: String,
    val clientName: String,
    val clientPhone: String,
    val clientAvatar: String,
    val eventName: String,
    val eventType: String,
    val eventDate: Date,
    val startTime: String,
    val endTime: String,
    val venue: String,
    val city: String,
    val daysUntilEvent: Int,
    val services: List<String>,
    val teamMembers: List<TeamMemberInfo>,
    val taskProgress: Int,
    val totalAmount: Double,
    val paidAmount: Double,
    val pendingAmount: Double,
    val advancePaymentDate: String,
    val paymentMode: String,
    val hasDocuments: Boolean,
    val currentPhase: String
)

data class TeamMemberInfo(
    val id: String,
    val name: String,
    val role: String,
    val avatarUrl: String
)

// Sample Data
fun getSampleActiveBookings(): List<ActiveBooking> {
    val calendar = Calendar.getInstance()
    
    return listOf(
        ActiveBooking(
            bookingId = "BK-20921",
            status = "Confirmed",
            lastActivity = "Catering confirmed 3 hrs ago",
            clientName = "Rahul Sharma",
            clientPhone = "+91-9876543210",
            clientAvatar = "https://randomuser.me/api/portraits/men/10.jpg",
            eventName = "Sharma-Verma Wedding Ceremony",
            eventType = "Wedding",
            eventDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 12) }.time,
            startTime = "6:00 PM",
            endTime = "11:00 PM",
            venue = "The Grand Palace Hall",
            city = "Mumbai",
            daysUntilEvent = 12,
            services = listOf("Photography", "DJ", "Catering", "Decor", "Lighting", "Makeup"),
            teamMembers = listOf(
                TeamMemberInfo("tm1", "Amit Kumar", "Photographer", "https://randomuser.me/api/portraits/men/1.jpg"),
                TeamMemberInfo("tm2", "Priya Shah", "Decorator", "https://randomuser.me/api/portraits/women/1.jpg"),
                TeamMemberInfo("tm3", "Rajesh Verma", "Caterer", "https://randomuser.me/api/portraits/men/2.jpg"),
                TeamMemberInfo("tm4", "Sneha Reddy", "Coordinator", "https://randomuser.me/api/portraits/women/2.jpg")
            ),
            taskProgress = 65,
            totalAmount = 500000.0,
            paidAmount = 200000.0,
            pendingAmount = 300000.0,
            advancePaymentDate = "15 Nov 2024",
            paymentMode = "Bank Transfer",
            hasDocuments = true,
            currentPhase = "Planning"
        ),
        ActiveBooking(
            bookingId = "BK-20918",
            status = "In Progress",
            lastActivity = "Team assigned 1 day ago",
            clientName = "TechCorp India",
            clientPhone = "+91-9876543211",
            clientAvatar = "https://randomuser.me/api/portraits/women/20.jpg",
            eventName = "Annual Tech Summit 2024",
            eventType = "Corporate",
            eventDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 5) }.time,
            startTime = "9:00 AM",
            endTime = "6:00 PM",
            venue = "Business Hub Convention Center",
            city = "Bangalore",
            daysUntilEvent = 5,
            services = listOf("Photography", "Catering", "Venue", "Music"),
            teamMembers = listOf(
                TeamMemberInfo("tm5", "Vikram Singh", "Event Manager", "https://randomuser.me/api/portraits/men/3.jpg"),
                TeamMemberInfo("tm6", "Kavita Mehta", "Tech Support", "https://randomuser.me/api/portraits/women/3.jpg")
            ),
            taskProgress = 80,
            totalAmount = 800000.0,
            paidAmount = 600000.0,
            pendingAmount = 200000.0,
            advancePaymentDate = "20 Nov 2024",
            paymentMode = "Online Payment",
            hasDocuments = true,
            currentPhase = "Execution"
        ),
        ActiveBooking(
            bookingId = "BK-20915",
            status = "Awaiting Payment",
            lastActivity = "Payment reminder sent 2 hrs ago",
            clientName = "Neha Kapoor",
            clientPhone = "+91-9876543212",
            clientAvatar = "https://randomuser.me/api/portraits/women/15.jpg",
            eventName = "Aarav's 5th Birthday Party",
            eventType = "Birthday",
            eventDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 8) }.time,
            startTime = "4:00 PM",
            endTime = "8:00 PM",
            venue = "Wonder Kids Party Hall",
            city = "Delhi",
            daysUntilEvent = 8,
            services = listOf("Decor", "Catering", "DJ"),
            teamMembers = listOf(
                TeamMemberInfo("tm7", "Pooja Malhotra", "Party Planner", "https://randomuser.me/api/portraits/women/4.jpg")
            ),
            taskProgress = 40,
            totalAmount = 75000.0,
            paidAmount = 25000.0,
            pendingAmount = 50000.0,
            advancePaymentDate = "25 Nov 2024",
            paymentMode = "Cash",
            hasDocuments = false,
            currentPhase = "Requirements"
        )
    )
}
