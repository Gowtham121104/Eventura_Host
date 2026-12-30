package com.eventura.app.ui.organizer.requests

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
 * Pending Requests Screen - Displays all new booking inquiries awaiting response
 * 
 * Features:
 * - Comprehensive request cards with all details
 * - Status-based color coding
 * - Quick actions (Approve, Reject, Send Quote, Chat)
 * - Urgency indicators
 * - Budget comparison
 * - Client communication options
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingRequestsScreen(
    onBackPressed: () -> Unit = {},
    onRequestClick: (String) -> Unit = {},
    onApproveRequest: (String) -> Unit = {},
    onRejectRequest: (String) -> Unit = {},
    onSendQuote: (String) -> Unit = {},
    onChatClient: (String) -> Unit = {},
    onCallClient: (String) -> Unit = {},
    onWhatsAppClient: (String) -> Unit = {},
    onViewActiveBookings: () -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf("All") }
    
    val pendingRequests = remember { getSamplePendingRequests() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Pending Requests",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            )
                        )
                        Text(
                            text = "${pendingRequests.size} requests awaiting response",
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
        if (pendingRequests.isEmpty()) {
            EmptyRequestsState(onViewActiveBookings = onViewActiveBookings)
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
                    RequestFilterChipsRow(
                        selectedFilter = selectedFilter,
                        onFilterSelected = { selectedFilter = it }
                    )
                }
                
                // Request cards
                items(pendingRequests) { request ->
                    PendingRequestCard(
                        request = request,
                        onRequestClick = { onRequestClick(request.requestId) },
                        onApprove = { onApproveRequest(request.requestId) },
                        onReject = { onRejectRequest(request.requestId) },
                        onSendQuote = { onSendQuote(request.requestId) },
                        onChat = { onChatClient(request.clientPhone) },
                        onCall = { onCallClient(request.clientPhone) },
                        onWhatsApp = { onWhatsAppClient(request.clientPhone) }
                    )
                }
            }
        }
    }
}

/**
 * Comprehensive Pending Request Card
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingRequestCard(
    request: PendingRequest,
    onRequestClick: () -> Unit = {},
    onApprove: () -> Unit = {},
    onReject: () -> Unit = {},
    onSendQuote: () -> Unit = {},
    onChat: () -> Unit = {},
    onCall: () -> Unit = {},
    onWhatsApp: () -> Unit = {}
) {
    Card(
        onClick = onRequestClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column {
            // Header with Request ID, Status, and Urgency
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
                            text = request.requestId,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.Accent
                            )
                        )
                        Text(
                            text = "Received ${request.receivedTimestamp}",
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
                        RequestStatusBadge(status = request.status)
                        if (request.isUrgent) {
                            UrgencyIndicator()
                        }
                    }
                }
            }
            
            // Main Content
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Client Information with Avatar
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
                                painter = rememberAsyncImagePainter(request.clientAvatar),
                                contentDescription = request.clientName,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                        
                        Column {
                            Text(
                                text = request.clientName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OrganizerColors.TextPrimary
                                )
                            )
                            Text(
                                text = "New Client",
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
                            onClick = onCall,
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
                            onClick = onWhatsApp,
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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Event Name with Type Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = request.eventName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        
                        EventTypeBadge(eventType = request.eventType)
                    }
                    
                    // Preferred Date & Time
                    RequestDetailRow(
                        icon = Icons.Filled.CalendarToday,
                        label = "Preferred Date",
                        value = "${formatRequestDate(request.preferredDate)} • ${request.preferredTime}"
                    )
                    
                    // Venue Preference
                    RequestDetailRow(
                        icon = Icons.Filled.LocationOn,
                        label = "Venue Preference",
                        value = request.venuePreference
                    )
                    
                    // Expected Guests
                    RequestDetailRow(
                        icon = Icons.Filled.Group,
                        label = "Expected Guests",
                        value = "${request.expectedGuests} people"
                    )
                    
                    // Budget Range
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = OrganizerColors.Accent.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Estimated Budget",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = OrganizerColors.TextSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                                Text(
                                    text = request.budgetRange,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = OrganizerColors.Accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            
                            if (request.budgetComparison.isNotBlank()) {
                                Surface(
                                    color = OrganizerColors.Info.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = request.budgetComparison,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        color = OrganizerColors.Info,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                
                Divider(
                    color = OrganizerColors.TextSecondary.copy(alpha = 0.2f),
                    modifier = Modifier.padding(vertical = 2.dp)
                )
                
                // Requested Services
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Requested Services (${request.requestedServices.size})",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = OrganizerColors.TextSecondary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(request.requestedServices) { service ->
                            ServiceRequestChip(service)
                        }
                    }
                }
                
                // Additional Notes
                if (request.additionalNotes.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = OrganizerColors.Secondary.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Notes,
                                    contentDescription = null,
                                    tint = OrganizerColors.Secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Special Requirements",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = OrganizerColors.TextPrimary
                                    )
                                )
                            }
                            Text(
                                text = request.additionalNotes,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.TextSecondary,
                                    lineHeight = 18.sp
                                )
                            )
                        }
                    }
                }
                
                // Calendar Conflict Warning
                if (request.hasConflict) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = OrganizerColors.EventCancelled.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                tint = OrganizerColors.EventCancelled,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Date conflict: Another event scheduled on this date",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.EventCancelled,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
                
                // Attachments Indicator
                if (request.hasAttachments) {
                    OutlinedButton(
                        onClick = onRequestClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OrganizerColors.Info
                        )
                    ) {
                        Icon(
                            Icons.Filled.AttachFile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("View Attachments (Mood Board, References)", fontSize = 13.sp)
                    }
                }
                
                Divider(
                    color = OrganizerColors.TextSecondary.copy(alpha = 0.2f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                
                // Action Buttons Row 1: Approve/Reject
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OrganizerColors.EventCancelled
                        )
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject", fontSize = 13.sp)
                    }
                    
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrganizerColors.EventUpcoming
                        )
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve", fontSize = 13.sp)
                    }
                }
                
                // Action Buttons Row 2: Send Quote/Chat
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSendQuote,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrganizerColors.Accent
                        )
                    ) {
                        Icon(Icons.Filled.RequestQuote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Send Quote", fontSize = 13.sp, color = OrganizerColors.BackgroundDark)
                    }
                    
                    OutlinedButton(
                        onClick = onChat,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OrganizerColors.Info
                        )
                    ) {
                        Icon(Icons.Filled.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Chat", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun RequestStatusBadge(status: String) {
    val (bgColor, textColor) = when (status.uppercase()) {
        "NEW" -> OrganizerColors.Info to Color.White
        "UNDER REVIEW" -> OrganizerColors.EventOnHold to Color.White
        "NEGOTIATION" -> OrganizerColors.EventCancelled to Color.White
        "AWAITING RESPONSE" -> OrganizerColors.Accent to OrganizerColors.BackgroundDark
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
fun UrgencyIndicator() {
    Surface(
        color = OrganizerColors.EventCancelled,
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.PriorityHigh,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = Color.White
            )
            Text(
                text = "URGENT",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EventTypeBadge(eventType: String) {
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
fun RequestDetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = OrganizerColors.Accent,
            modifier = Modifier.size(18.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = OrganizerColors.TextSecondary,
                    fontSize = 11.sp
                )
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
fun ServiceRequestChip(service: String) {
    Surface(
        color = OrganizerColors.Primary.copy(alpha = 0.2f),
        shape = RoundedCornerShape(8.dp),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            brush = Brush.linearGradient(listOf(OrganizerColors.Primary, OrganizerColors.Primary))
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                getServiceIconForRequest(service),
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
fun RequestFilterChipsRow(selectedFilter: String, onFilterSelected: (String) -> Unit) {
    val filters = listOf("All", "New", "Under Review", "Negotiation", "Urgent")
    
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
fun EmptyRequestsState(onViewActiveBookings: () -> Unit) {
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
                Icons.Filled.Inbox,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = OrganizerColors.TextSecondary.copy(alpha = 0.3f)
            )
            Text(
                text = "No Pending Requests",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = OrganizerColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "No pending requests at the moment —\nstay tuned for new inquiries.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextSecondary
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onViewActiveBookings,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrganizerColors.Accent
                )
            ) {
                Icon(Icons.Filled.BookmarkAdded, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Active Bookings", color = OrganizerColors.BackgroundDark)
            }
        }
    }
}

// Helper functions
fun formatRequestDate(date: Date): String {
    val format = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
    return format.format(date)
}

fun getServiceIconForRequest(service: String): ImageVector {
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
data class PendingRequest(
    val requestId: String,
    val status: String,
    val receivedTimestamp: String,
    val isUrgent: Boolean,
    val clientName: String,
    val clientPhone: String,
    val clientAvatar: String,
    val eventName: String,
    val eventType: String,
    val preferredDate: Date,
    val preferredTime: String,
    val venuePreference: String,
    val expectedGuests: Int,
    val budgetRange: String,
    val budgetComparison: String,
    val requestedServices: List<String>,
    val additionalNotes: String,
    val hasConflict: Boolean,
    val hasAttachments: Boolean
)

// Sample Data
fun getSamplePendingRequests(): List<PendingRequest> {
    val calendar = Calendar.getInstance()
    
    return listOf(
        PendingRequest(
            requestId = "PR-10452",
            status = "New",
            receivedTimestamp = "3 hours ago",
            isUrgent = true,
            clientName = "Ananya Iyer",
            clientPhone = "+91-9876543220",
            clientAvatar = "https://randomuser.me/api/portraits/women/25.jpg",
            eventName = "Iyer-Desai Grand Wedding",
            eventType = "Wedding",
            preferredDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 45) }.time,
            preferredTime = "Evening 5:00 PM - 11:00 PM",
            venuePreference = "Luxury Banquet Hall, Preferred in South Mumbai",
            expectedGuests = 500,
            budgetRange = "₹8,00,000 - ₹12,00,000",
            budgetComparison = "Above Average",
            requestedServices = listOf("Photography", "Videography", "DJ", "Catering", "Decor", "Lighting", "Makeup"),
            additionalNotes = "Theme: Traditional South Indian with modern twist. Need Mehendi & Sangeet setup. Reference: Royal Maratha style decoration.",
            hasConflict = false,
            hasAttachments = true
        ),
        PendingRequest(
            requestId = "PR-10449",
            status = "Under Review",
            receivedTimestamp = "1 day ago",
            isUrgent = false,
            clientName = "GlobalTech Solutions",
            clientPhone = "+91-9876543221",
            clientAvatar = "https://randomuser.me/api/portraits/men/30.jpg",
            eventName = "Annual Leadership Summit",
            eventType = "Corporate",
            preferredDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 60) }.time,
            preferredTime = "Full Day 9:00 AM - 6:00 PM",
            venuePreference = "5-star Hotel Conference Center, Bangalore preferred",
            expectedGuests = 300,
            budgetRange = "₹15,00,000 - ₹20,00,000",
            budgetComparison = "Premium",
            requestedServices = listOf("Venue", "Catering", "Photography", "Music", "Lighting"),
            additionalNotes = "Require breakout rooms for workshops. High-quality AV equipment essential. Vegan meal options needed.",
            hasConflict = false,
            hasAttachments = true
        ),
        PendingRequest(
            requestId = "PR-10447",
            status = "Negotiation",
            receivedTimestamp = "2 days ago",
            isUrgent = true,
            clientName = "Rohit Malhotra",
            clientPhone = "+91-9876543222",
            clientAvatar = "https://randomuser.me/api/portraits/men/35.jpg",
            eventName = "Tia's Sweet 16 Birthday",
            eventType = "Birthday",
            preferredDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 15) }.time,
            preferredTime = "Evening 6:00 PM - 10:00 PM",
            venuePreference = "Outdoor Garden Venue or Beach Resort",
            expectedGuests = 150,
            budgetRange = "₹1,50,000 - ₹2,50,000",
            budgetComparison = "Standard",
            requestedServices = listOf("Decor", "DJ", "Catering", "Photography"),
            additionalNotes = "Theme: Hollywood Red Carpet. Need photo booth with props. Birthday girl loves pink and gold colors.",
            hasConflict = true,
            hasAttachments = false
        ),
        PendingRequest(
            requestId = "PR-10445",
            status = "Awaiting Response",
            receivedTimestamp = "3 days ago",
            isUrgent = false,
            clientName = "Meera Krishnan",
            clientPhone = "+91-9876543223",
            clientAvatar = "https://randomuser.me/api/portraits/women/40.jpg",
            eventName = "College Annual Fest - TechFiesta",
            eventType = "Festival",
            preferredDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 30) }.time,
            preferredTime = "2 Days Event - 10:00 AM - 8:00 PM",
            venuePreference = "College Campus Open Ground",
            expectedGuests = 2000,
            budgetRange = "₹5,00,000 - ₹7,00,000",
            budgetComparison = "Good Value",
            requestedServices = listOf("Music", "DJ", "Lighting", "Decor", "Catering"),
            additionalNotes = "Multi-stage setup required. EDM Night on Day 1, Cultural programs on Day 2. Food stalls for students.",
            hasConflict = false,
            hasAttachments = true
        )
    )
}
