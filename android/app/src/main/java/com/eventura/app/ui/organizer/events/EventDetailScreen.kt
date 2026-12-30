package com.eventura.app.ui.organizer.events

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.eventura.app.config.ImageConfig
import com.eventura.app.data.models.organizer.*
import com.eventura.app.ui.theme.organizer.OrganizerColors
import com.eventura.app.ui.theme.organizer.OrganizerDimensions
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

/**
 * Event Detail Screen
 * Shows complete event information with all details
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    eventId: String,
    onNavigateBack: () -> Unit = {},
    onEditEvent: () -> Unit = {},
    onMessageClient: () -> Unit = {},
    onAddTeamMember: () -> Unit = {},
    onViewPayments: () -> Unit = {}
) {
    // No events endpoint exists yet (see IMPLEMENTATION_PLAN §4), so the screen
    // renders a neutral shell rather than invented client/venue details.
    val event = remember { getPlaceholderEventDetail(eventId) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Event Details") },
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
                    IconButton(onClick = onEditEvent) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "Edit",
                            tint = OrganizerColors.TextPrimary
                        )
                    }
                    IconButton(onClick = { /* Share */ }) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = "Share",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(OrganizerColors.BackgroundDark)
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(OrganizerDimensions.SpaceMedium)
        ) {
            // Header image banner
            item {
                EventHeaderBanner(event)
            }
            
            // Basic info section
            item {
                BasicInfoSection(event, onMessageClient)
            }
            
            // Financial summary
            item {
                FinancialSummarySection(event, onViewPayments)
            }
            
            // Team members
            item {
                TeamMembersSection(event, onAddTeamMember)
            }
            
            // Booked services
            item {
                BookedServicesSection(event)
            }
            
            // Tasks section
            item {
                TasksSection(event)
            }
            
            // Notes section
            item {
                NotesSection(event)
            }
            
            // Add bottom padding
            item {
                Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceLarge))
            }
        }
    }
}

/**
 * Header banner with event image
 */
@Composable
fun EventHeaderBanner(event: OrganizerEvent) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(OrganizerDimensions.EventHeaderHeight)
    ) {
        // Background image
        Image(
            painter = rememberAsyncImagePainter(event.headerImageUrl),
            contentDescription = null,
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
                        ),
                        startY = 200f
                    )
                )
        )
        
        // Content
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(OrganizerDimensions.PaddingLarge)
        ) {
            CategoryBadge(event.category.displayName)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = event.title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            EventStatusChip(event.status)
        }
    }
}

/**
 * Basic information section
 */
@Composable
fun BasicInfoSection(event: OrganizerEvent, onMessageClient: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = OrganizerDimensions.ScreenPadding),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.CardDark
        ),
        shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OrganizerDimensions.CardPadding)
        ) {
            Text(
                text = "Event Information",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            
            Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceMedium))
            
            // Date & Time
            InfoRow(
                icon = Icons.Filled.CalendarToday,
                label = "Date & Time",
                value = "${formatFullDate(event.startDate)} - ${formatTime(event.endDate)}"
            )
            
            Divider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = OrganizerColors.Divider
            )
            
            // Venue
            InfoRow(
                icon = Icons.Filled.LocationOn,
                label = "Venue",
                value = "${event.venue}\n${event.venueAddress}"
            )
            
            Divider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = OrganizerColors.Divider
            )
            
            // Client
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoRow(
                    icon = Icons.Filled.Person,
                    label = "Client",
                    value = event.clientName,
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(onClick = onMessageClient) {
                    Icon(
                        Icons.Filled.Message,
                        contentDescription = "Message Client",
                        tint = OrganizerColors.Accent
                    )
                }
            }
            
            Divider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = OrganizerColors.Divider
            )
            
            // Description
            Column {
                Text(
                    text = "Description",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = OrganizerColors.TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextPrimary
                    )
                )
            }
        }
    }
}

/**
 * Info row component
 */
@Composable
fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = OrganizerColors.Accent,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = OrganizerColors.TextSecondary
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

/**
 * Financial summary section
 */
@Composable
fun FinancialSummarySection(event: OrganizerEvent, onViewPayments: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = OrganizerDimensions.ScreenPadding),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.CardDark
        ),
        shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OrganizerDimensions.CardPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Financial Summary",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.TextPrimary
                    )
                )
                TextButton(onClick = onViewPayments) {
                    Text("View Payments", color = OrganizerColors.Accent)
                }
            }
            
            Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceMedium))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OrganizerDimensions.SpaceSmall)
            ) {
                FinancialCard(
                    label = "Total Revenue",
                    amount = event.totalRevenue,
                    color = OrganizerColors.Info,
                    modifier = Modifier.weight(1f)
                )
                FinancialCard(
                    label = "Paid",
                    amount = event.paidAmount,
                    color = OrganizerColors.Success,
                    modifier = Modifier.weight(1f)
                )
                FinancialCard(
                    label = "Remaining",
                    amount = event.remainingAmount,
                    color = OrganizerColors.Warning,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun FinancialCard(
    label: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = OrganizerColors.TextSecondary
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatCurrency(amount),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

/**
 * Team members section
 */
@Composable
fun TeamMembersSection(event: OrganizerEvent, onAddTeamMember: () -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = OrganizerDimensions.ScreenPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Team Members",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            TextButton(onClick = onAddTeamMember) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add", color = OrganizerColors.Accent)
            }
        }
        
        Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceSmall))
        
        if (event.assignedTeamMembers.isEmpty()) {
            EmptyTeamState(onAddTeamMember)
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(event.assignedTeamMembers) { memberId ->
                    TeamMemberAvatar(memberId)
                }
            }
        }
    }
}

@Composable
fun TeamMemberAvatar(memberId: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(60.dp),
            shape = CircleShape,
            color = OrganizerColors.Primary
        ) {
            Icon(
                Icons.Filled.Person,
                contentDescription = null,
                tint = OrganizerColors.TextPrimary,
                modifier = Modifier.padding(12.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Member $memberId",
            style = MaterialTheme.typography.labelSmall.copy(
                color = OrganizerColors.TextSecondary
            )
        )
    }
}

@Composable
fun EmptyTeamState(onAdd: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.CardDark
        ),
        shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OrganizerDimensions.PaddingLarge),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "No team members assigned yet",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextSecondary
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrganizerColors.Primary
                )
            ) {
                Text("Assign Team Members")
            }
        }
    }
}

/**
 * Booked services section
 */
@Composable
fun BookedServicesSection(event: OrganizerEvent) {
    Column(
        modifier = Modifier.padding(horizontal = OrganizerDimensions.ScreenPadding)
    ) {
        Text(
            text = "Booked Services",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = OrganizerColors.TextPrimary
            )
        )
        
        Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceSmall))
        
        if (event.bookedServices.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = OrganizerColors.CardDark
                ),
                shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
            ) {
                Text(
                    text = "No services booked yet",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextSecondary
                    ),
                    modifier = Modifier.padding(OrganizerDimensions.CardPadding)
                )
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = OrganizerColors.CardDark
                ),
                shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
            ) {
                Column(modifier = Modifier.padding(OrganizerDimensions.CardPadding)) {
                    event.bookedServices.forEach { service ->
                        ServiceItem(service)
                        if (service != event.bookedServices.last()) {
                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = OrganizerColors.Divider
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceItem(service: BookedService) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = service.serviceName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            Text(
                text = service.vendorName,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = OrganizerColors.TextSecondary
                )
            )
        }
        Text(
            text = formatCurrency(service.cost),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = OrganizerColors.Accent
            )
        )
    }
}

/**
 * Tasks section
 */
@Composable
fun TasksSection(event: OrganizerEvent) {
    Column(
        modifier = Modifier.padding(horizontal = OrganizerDimensions.ScreenPadding)
    ) {
        Text(
            text = "Tasks & Checklist",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = OrganizerColors.TextPrimary
            )
        )
        
        Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceSmall))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = OrganizerColors.CardDark
            ),
            shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
        ) {
            Text(
                text = if (event.tasks.isEmpty()) "No tasks created" else "${event.tasks.size} tasks",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextSecondary
                ),
                modifier = Modifier.padding(OrganizerDimensions.CardPadding)
            )
        }
    }
}

/**
 * Notes section
 */
@Composable
fun NotesSection(event: OrganizerEvent) {
    Column(
        modifier = Modifier.padding(horizontal = OrganizerDimensions.ScreenPadding)
    ) {
        Text(
            text = "Notes",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = OrganizerColors.TextPrimary
            )
        )
        
        Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceSmall))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = OrganizerColors.CardDark
            ),
            shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
        ) {
            Text(
                text = event.notes.ifEmpty { "No notes added" },
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (event.notes.isEmpty()) OrganizerColors.TextSecondary else OrganizerColors.TextPrimary
                ),
                modifier = Modifier.padding(OrganizerDimensions.CardPadding)
            )
        }
    }
}

// Helper functions
fun formatFullDate(date: Date): String {
    val dateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
    return dateFormat.format(date)
}

fun formatTime(date: Date): String {
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return timeFormat.format(date)
}

fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(amount)
}

/**
 * Neutral event shell used until the events endpoint exists.
 * Deliberately contains no invented client names, phone numbers or addresses —
 * those fields render as "Not provided" / "To be confirmed" instead.
 */
fun getPlaceholderEventDetail(eventId: String): OrganizerEvent {
    val calendar = Calendar.getInstance()
    return OrganizerEvent(
        id = eventId,
        title = "Event details",
        category = EventCategory.WEDDING,
        description = "Full event details will appear here once the event is created.",
        startDate = calendar.apply { add(Calendar.DAY_OF_MONTH, 5) }.time,
        endDate = calendar.apply { add(Calendar.HOUR, 6) }.time,
        venue = "Venue to be confirmed",
        venueAddress = "Address not provided",
        status = EventStatus.UPCOMING,
        budget = 0.0,
        clientId = "",
        clientName = "Not provided",
        clientContact = "Not provided",
        thumbnailImageUrl = ImageConfig.EventImages.WEDDING,
        headerImageUrl = ImageConfig.EventImages.WEDDING_HEADER,
        assignedTeamMembers = emptyList(),
        bookedServices = emptyList(),
        notes = "No notes yet.",
        tasks = listOf(),
        totalRevenue = 0.0,
        paidAmount = 0.0,
        remainingAmount = 0.0,
        createdAt = Date(),
        updatedAt = Date()
    )
}
