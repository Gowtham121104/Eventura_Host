package com.eventura.app.ui.organizer.events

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
import com.eventura.app.data.models.organizer.*
import com.eventura.app.ui.theme.organizer.OrganizerColors
import com.eventura.app.ui.theme.organizer.OrganizerDimensions
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * Upcoming Events Screen - Detailed view of all upcoming events
 * 
 * Features:
 * - Full event details in card layout
 * - Sorting and filtering options
 * - Event status with color coding
 * - Countdown timers
 * - Quick actions (Call, WhatsApp, View Details)
 * - Empty state handling
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingEventsScreen(
    onBackPressed: () -> Unit = {},
    onEventClick: (String) -> Unit = {},
    onCallClient: (String) -> Unit = {},
    onWhatsAppClient: (String) -> Unit = {},
    onCreateEvent: () -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedSort by remember { mutableStateOf("Date") }
    var showFilterDialog by remember { mutableStateOf(false) }
    
    val upcomingEvents = remember { getSampleUpcomingEventsDetailed() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Upcoming Events",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            )
                        )
                        Text(
                            text = "${upcomingEvents.size} events scheduled",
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
                    IconButton(onClick = { showFilterDialog = true }) {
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
        if (upcomingEvents.isEmpty()) {
            EmptyEventsState(onCreateEvent = onCreateEvent)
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
                    FilterChipsRow(
                        selectedFilter = selectedFilter,
                        onFilterSelected = { selectedFilter = it }
                    )
                }
                
                // Event cards
                items(upcomingEvents) { event ->
                    DetailedEventCard(
                        event = event,
                        onEventClick = { onEventClick(event.id) },
                        onCallClient = { onCallClient(event.clientPhone) },
                        onWhatsAppClient = { onWhatsAppClient(event.clientPhone) }
                    )
                }
            }
        }
    }
}

/**
 * Detailed Event Card with all information
 */
@Composable
fun DetailedEventCard(
    event: UpcomingEventDetailed,
    onEventClick: () -> Unit = {},
    onCallClient: () -> Unit = {},
    onWhatsAppClient: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column {
            // Event Image Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(event.imageUrl),
                    contentDescription = event.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                // Gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    OrganizerColors.BackgroundDark.copy(alpha = 0.8f)
                                )
                            )
                        )
                )
                
                // Event Type Badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    color = getEventTypeColor(event.eventType),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = event.eventType,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Countdown Badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    color = OrganizerColors.Accent,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = OrganizerColors.BackgroundDark
                        )
                        Text(
                            text = getCountdown(event.eventDate),
                            color = OrganizerColors.BackgroundDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            // Event Details
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Title
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.TextPrimary
                    )
                )
                
                // Date & Time
                EventDetailRow(
                    icon = Icons.Filled.CalendarToday,
                    label = "Date & Time",
                    value = "${formatDetailedEventDate(event.eventDate)} • ${event.startTime} - ${event.endTime}"
                )
                
                // Venue
                EventDetailRow(
                    icon = Icons.Filled.LocationOn,
                    label = "Venue",
                    value = "${event.venue}, ${event.city}"
                )
                
                // Client
                EventDetailRow(
                    icon = Icons.Filled.Person,
                    label = "Client",
                    value = event.clientName
                )
                
                Divider(
                    color = OrganizerColors.TextSecondary.copy(alpha = 0.2f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                
                // Event Progress Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Event Progress",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = OrganizerColors.TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Surface(
                        color = getProgressStatusColor(event.progressStatus),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = event.progressStatus,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                // Task Progress
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tasks Completed",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.TextSecondary
                            )
                        )
                        Text(
                            text = "${event.completedTasks}/${event.totalTasks}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.Accent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    LinearProgressIndicator(
                        progress = event.completedTasks.toFloat() / event.totalTasks,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = OrganizerColors.Accent,
                        trackColor = OrganizerColors.TextSecondary.copy(alpha = 0.2f)
                    )
                }
                
                // Services
                if (event.services.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Included Services",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OrganizerColors.TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(event.services) { service ->
                                ServiceChip(service)
                            }
                        }
                    }
                }
                
                // Team Members
                if (event.teamMembers.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Assigned Team",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OrganizerColors.TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(-12.dp)
                        ) {
                            items(event.teamMembers) { member ->
                                TeamMemberAvatar(member)
                            }
                        }
                    }
                }
                
                // Budget & Payment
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
                        PaymentInfoColumn("Total", "₹${formatAmount(event.totalBudget)}", OrganizerColors.TextPrimary)
                        PaymentInfoColumn("Paid", "₹${formatAmount(event.paidAmount)}", OrganizerColors.EventOngoing)
                        PaymentInfoColumn("Pending", "₹${formatAmount(event.pendingAmount)}", OrganizerColors.EventOnHold)
                    }
                }
                
                // Special Notes
                if (event.specialNotes.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = OrganizerColors.Accent.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Filled.Info,
                                contentDescription = null,
                                tint = OrganizerColors.Accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = event.specialNotes,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.TextSecondary,
                                    lineHeight = 18.sp
                                )
                            )
                        }
                    }
                }
                
                // Quick Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCallClient,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OrganizerColors.EventOngoing
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = Brush.linearGradient(listOf(OrganizerColors.EventOngoing, OrganizerColors.EventOngoing))
                        )
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Call", fontSize = 13.sp)
                    }
                    
                    OutlinedButton(
                        onClick = onWhatsAppClient,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OrganizerColors.EventUpcoming
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = Brush.linearGradient(listOf(OrganizerColors.EventUpcoming, OrganizerColors.EventUpcoming))
                        )
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 13.sp)
                    }
                    
                    Button(
                        onClick = onEventClick,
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
fun EventDetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
fun ServiceChip(service: String) {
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
fun TeamMemberAvatar(member: TeamMember) {
    Box(
        modifier = Modifier
            .size(40.dp)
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
fun PaymentInfoColumn(label: String, amount: String, color: Color) {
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
fun FilterChipsRow(selectedFilter: String, onFilterSelected: (String) -> Unit) {
    val filters = listOf("All", "Wedding", "Corporate", "Birthday", "Concert", "Festival")
    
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
fun EmptyEventsState(onCreateEvent: () -> Unit) {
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
                Icons.Filled.EventNote,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = OrganizerColors.TextSecondary.copy(alpha = 0.3f)
            )
            Text(
                text = "No Upcoming Events Yet",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = OrganizerColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Start planning your next event",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextSecondary
                )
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

// Helper functions
fun getCountdown(eventDate: Date): String {
    val now = Date()
    val diff = eventDate.time - now.time
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff) % 24
    
    return when {
        days > 0 -> "$days days ${hours}h left"
        hours > 0 -> "${hours}h left"
        else -> "Today"
    }
}

fun formatDetailedEventDate(date: Date): String {
    val format = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
    return format.format(date)
}

fun formatAmount(amount: Double): String {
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

fun getProgressStatusColor(status: String): Color {
    return when (status.uppercase()) {
        "PLANNING" -> Color(0xFF2196F3)
        "SETUP" -> Color(0xFFFF9800)
        "READY" -> Color(0xFF4CAF50)
        "FINAL TOUCH" -> Color(0xFFFFB300)
        "IN PROGRESS" -> Color(0xFF9C27B0)
        else -> OrganizerColors.TextSecondary
    }
}

fun getServiceIcon(service: String): ImageVector {
    return when (service.uppercase()) {
        "PHOTOGRAPHY" -> Icons.Filled.CameraAlt
        "DJ" -> Icons.Filled.MusicNote
        "CATERING" -> Icons.Filled.Restaurant
        "DECOR" -> Icons.Filled.Palette
        "VENUE" -> Icons.Filled.Place
        else -> Icons.Filled.CheckCircle
    }
}

// Data models
data class UpcomingEventDetailed(
    val id: String,
    val title: String,
    val eventType: String,
    val eventDate: Date,
    val startTime: String,
    val endTime: String,
    val venue: String,
    val city: String,
    val clientName: String,
    val clientPhone: String,
    val progressStatus: String,
    val completedTasks: Int,
    val totalTasks: Int,
    val services: List<String>,
    val teamMembers: List<TeamMember>,
    val totalBudget: Double,
    val paidAmount: Double,
    val pendingAmount: Double,
    val specialNotes: String,
    val imageUrl: String
)

data class TeamMember(
    val id: String,
    val name: String,
    val role: String,
    val avatarUrl: String
)

// Sample data
fun getSampleUpcomingEventsDetailed(): List<UpcomingEventDetailed> {
    val calendar = Calendar.getInstance()
    
    return listOf(
        UpcomingEventDetailed(
            id = "evt_001",
            title = "Sharma-Patel Wedding Ceremony",
            eventType = "Wedding",
            eventDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 5) }.time,
            startTime = "6:00 PM",
            endTime = "11:00 PM",
            venue = "The Grand Palace",
            city = "Mumbai",
            clientName = "Rahul Sharma",
            clientPhone = "+91-9876543210",
            progressStatus = "Ready",
            completedTasks = 18,
            totalTasks = 20,
            services = listOf("Photography", "DJ", "Catering", "Decor", "Venue"),
            teamMembers = listOf(
                TeamMember("tm1", "Amit Kumar", "Photographer", "https://randomuser.me/api/portraits/men/1.jpg"),
                TeamMember("tm2", "Priya Shah", "Decorator", "https://randomuser.me/api/portraits/women/1.jpg"),
                TeamMember("tm3", "Rajesh Verma", "Caterer", "https://randomuser.me/api/portraits/men/2.jpg")
            ),
            totalBudget = 500000.0,
            paidAmount = 350000.0,
            pendingAmount = 150000.0,
            specialNotes = "Theme: Royal Purple & Gold. Client requested live band for sangeet ceremony.",
            imageUrl = ImageConfig.EventImages.WEDDING
        ),
        UpcomingEventDetailed(
            id = "evt_002",
            title = "Tech Summit 2024",
            eventType = "Corporate",
            eventDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 3) }.time,
            startTime = "9:00 AM",
            endTime = "6:00 PM",
            venue = "Business Hub Convention Center",
            city = "Bangalore",
            clientName = "TechCorp India",
            clientPhone = "+91-9876543211",
            progressStatus = "Setup",
            completedTasks = 12,
            totalTasks = 15,
            services = listOf("Photography", "Catering", "Venue"),
            teamMembers = listOf(
                TeamMember("tm4", "Sneha Reddy", "Event Manager", "https://randomuser.me/api/portraits/women/2.jpg"),
                TeamMember("tm5", "Vikram Singh", "Tech Support", "https://randomuser.me/api/portraits/men/3.jpg")
            ),
            totalBudget = 800000.0,
            paidAmount = 400000.0,
            pendingAmount = 400000.0,
            specialNotes = "Need strong WiFi setup for 500+ attendees. AV equipment must be tested.",
            imageUrl = ImageConfig.EventImages.CORPORATE
        ),
        UpcomingEventDetailed(
            id = "evt_003",
            title = "Aarav's 5th Birthday Bash",
            eventType = "Birthday",
            eventDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 8) }.time,
            startTime = "4:00 PM",
            endTime = "8:00 PM",
            venue = "Wonder Kids Party Hall",
            city = "Delhi",
            clientName = "Neha Kapoor",
            clientPhone = "+91-9876543212",
            progressStatus = "Planning",
            completedTasks = 5,
            totalTasks = 10,
            services = listOf("Decor", "Catering", "DJ"),
            teamMembers = listOf(
                TeamMember("tm6", "Pooja Malhotra", "Party Planner", "https://randomuser.me/api/portraits/women/3.jpg")
            ),
            totalBudget = 75000.0,
            paidAmount = 25000.0,
            pendingAmount = 50000.0,
            specialNotes = "Theme: Superhero. Kids menu required. Bouncy castle and magic show confirmed.",
            imageUrl = ImageConfig.EventImages.BIRTHDAY
        )
    )
}
