package com.eventura.app.ui.organizer.events

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.eventura.app.data.models.organizer.EventStatus
import com.eventura.app.data.models.organizer.OrganizerEvent
import com.eventura.app.ui.theme.organizer.OrganizerColors
import com.eventura.app.ui.theme.organizer.OrganizerDimensions
import java.text.SimpleDateFormat
import java.util.*

/**
 * Events List Screen
 * Displays all events with filtering by status
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsListScreen(
    onNavigateBack: () -> Unit = {},
    onCreateEvent: () -> Unit = {},
    onEventClick: (String) -> Unit = {},
    onEditEvent: (String) -> Unit = {},
    onDuplicateEvent: (String) -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf(EventStatus.UPCOMING) }
    var showFilterMenu by remember { mutableStateOf(false) }
    
    // Sample data - replace with ViewModel
    val allEvents = remember { getSampleEvents() }
    val filteredEvents = allEvents.filter { it.status == selectedFilter }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "My Events",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            )
                        )
                        Text(
                            text = "${filteredEvents.size} ${selectedFilter.displayName}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.TextSecondary
                            )
                        )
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
                    IconButton(onClick = { showFilterMenu = true }) {
                        Icon(
                            Icons.Filled.FilterList,
                            contentDescription = "Filter",
                            tint = OrganizerColors.TextPrimary
                        )
                    }
                    
                    // Filter dropdown
                    DropdownMenu(
                        expanded = showFilterMenu,
                        onDismissRequest = { showFilterMenu = false }
                    ) {
                        EventStatus.values().forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status.displayName) },
                                onClick = {
                                    selectedFilter = status
                                    showFilterMenu = false
                                },
                                leadingIcon = {
                                    if (selectedFilter == status) {
                                        Icon(Icons.Filled.Check, contentDescription = null)
                                    }
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrganizerColors.SurfaceDark
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateEvent,
                containerColor = OrganizerColors.Primary,
                contentColor = OrganizerColors.TextPrimary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create Event")
            }
        }
    ) { paddingValues ->
        if (filteredEvents.isEmpty()) {
            EmptyEventsState(
                status = selectedFilter,
                onCreateEvent = onCreateEvent,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OrganizerColors.BackgroundDark)
                    .padding(paddingValues),
                contentPadding = PaddingValues(OrganizerDimensions.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(OrganizerDimensions.SpaceMedium)
            ) {
                items(filteredEvents) { event ->
                    EventCard(
                        event = event,
                        onClick = { onEventClick(event.id) },
                        onEdit = { onEditEvent(event.id) },
                        onDuplicate = { onDuplicateEvent(event.id) }
                    )
                }
            }
        }
    }
}

/**
 * Event card component
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventCard(
    event: OrganizerEvent,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(OrganizerDimensions.EventCardHeight),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.CardDark
        ),
        shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background image
            Image(
                painter = rememberAsyncImagePainter(event.thumbnailImageUrl),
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
                                OrganizerColors.BackgroundDark.copy(alpha = 0.9f)
                            ),
                            startY = 100f
                        )
                    )
            )
            
            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(OrganizerDimensions.CardPadding),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top row - Category badge and menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CategoryBadge(event.category.displayName)
                    
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                Icons.Filled.MoreVert,
                                contentDescription = "More",
                                tint = OrganizerColors.TextPrimary
                            )
                        }
                        
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                onClick = {
                                    onEdit()
                                    showMenu = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Edit, contentDescription = null)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Duplicate") },
                                onClick = {
                                    onDuplicate()
                                    showMenu = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null)
                                }
                            )
                        }
                    }
                }
                
                // Bottom content
                Column {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = OrganizerColors.TextPrimary
                        ),
                        maxLines = 2
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.CalendarToday,
                            contentDescription = null,
                            tint = OrganizerColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatEventDate(event.startDate),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OrganizerColors.TextSecondary
                            )
                        )
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Icon(
                            Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = OrganizerColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = event.venue,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OrganizerColors.TextSecondary
                            ),
                            maxLines = 1
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EventStatusChip(event.status)
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.People,
                                contentDescription = null,
                                tint = OrganizerColors.Accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = event.clientName,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.Accent
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Category badge
 */
@Composable
fun CategoryBadge(category: String) {
    Surface(
        color = OrganizerColors.Primary.copy(alpha = 0.3f),
        shape = RoundedCornerShape(OrganizerDimensions.ChipCornerRadius)
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.labelSmall.copy(
                color = OrganizerColors.Primary,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/**
 * Event status chip
 */
@Composable
fun EventStatusChip(status: EventStatus) {
    val backgroundColor = when (status) {
        EventStatus.UPCOMING -> OrganizerColors.EventUpcoming
        EventStatus.ONGOING -> OrganizerColors.EventOngoing
        EventStatus.COMPLETED -> OrganizerColors.EventCompleted
        EventStatus.CANCELLED -> OrganizerColors.EventCancelled
        EventStatus.ON_HOLD -> OrganizerColors.EventOnHold
    }
    
    Surface(
        color = backgroundColor.copy(alpha = 0.2f),
        shape = RoundedCornerShape(OrganizerDimensions.ChipCornerRadius)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(backgroundColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = status.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = backgroundColor,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

/**
 * Empty state when no events
 */
@Composable
fun EmptyEventsState(
    status: EventStatus,
    onCreateEvent: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(OrganizerColors.BackgroundDark)
            .padding(OrganizerDimensions.PaddingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = rememberAsyncImagePainter(ImageConfig.EMPTY_STATE_NO_EVENTS),
            contentDescription = null,
            modifier = Modifier
                .size(200.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop
        )
        
        Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceLarge))
        
        Text(
            text = "No ${status.displayName} Events",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = OrganizerColors.TextPrimary
            )
        )
        
        Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceSmall))
        
        Text(
            text = "Start creating amazing events for your clients",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = OrganizerColors.TextSecondary
            )
        )
        
        Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceLarge))
        
        Button(
            onClick = onCreateEvent,
            colors = ButtonDefaults.buttonColors(
                containerColor = OrganizerColors.Primary
            ),
            shape = RoundedCornerShape(OrganizerDimensions.ButtonCornerRadius)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create First Event")
        }
    }
}

// Helper functions
fun formatEventDate(date: Date): String {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
    return dateFormat.format(date)
}

fun getSampleEvents(): List<OrganizerEvent> {
    // Return sample events with different statuses
    // In production, this would come from ViewModel
    return listOf(
        // Add sample events here - same as in Dashboard
    )
}
