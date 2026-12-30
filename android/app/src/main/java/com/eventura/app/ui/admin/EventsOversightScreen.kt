package com.eventura.app.ui.admin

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eventura.app.ui.theme.admin.AdminColors
import com.eventura.app.ui.theme.admin.AdminDimensions
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsOversightScreen(
    onBackPressed: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedEventType by remember { mutableStateOf("All") }
    var selectedStatus by remember { mutableStateOf("All") }
    
    val events = remember { getSampleEvents() }
    val filteredEvents = events.filter { event ->
        (searchQuery.isEmpty() || 
         event.title.contains(searchQuery, ignoreCase = true) ||
         event.organizer.contains(searchQuery, ignoreCase = true)) &&
        (selectedEventType == "All" || event.type == selectedEventType) &&
        (selectedStatus == "All" || event.status == selectedStatus)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Events Oversight",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = AdminColors.TextPrimary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AdminColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminColors.Surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(AdminColors.Background)
                .padding(paddingValues),
            contentPadding = PaddingValues(AdminDimensions.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
        ) {
            // Search and Filters
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
                ) {
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search events...") },
                        placeholder = { Text("Search by title or organizer") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear")
                                }
                            }
                        } else null,
                        shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
                    )
                    
                    // Filters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                    ) {
                        // Event Type Filter - Simplified dropdown implementation
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Event Type",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = AdminColors.TextSecondary
                                )
                            )
                            Text(
                                text = selectedEventType,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = AdminDimensions.SpaceSmall)
                            )
                        }
                        
                        // Status Filter - Simplified dropdown implementation
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Status",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = AdminColors.TextSecondary
                                )
                            )
                            Text(
                                text = selectedStatus,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = AdminDimensions.SpaceSmall)
                            )
                        }
                    }
                }
            }
            
            // Events Table
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = AdminColors.CardBackground
                    ),
                    shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AdminDimensions.CardPadding),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Event",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = "Organizer",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1.5f)
                            )
                            Text(
                                text = "Date",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Status",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Actions",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                        }
                        
                        Divider(color = AdminColors.Divider)
                        
                        // Event Rows
                        if (filteredEvents.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AdminDimensions.SpaceLarge),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No events found",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = AdminColors.TextSecondary
                                    )
                                )
                            }
                        } else {
                            filteredEvents.forEachIndexed { index, event ->
                                EventRow(event = event)
                                if (index < filteredEvents.size - 1) {
                                    Divider(color = AdminColors.Divider)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventRow(event: Event) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Event Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = event.id,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Organizer
        Text(
            text = event.organizer,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Date
        Text(
            text = formatDate(event.date),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1f)
        )
        
        // Status
        Box(
            modifier = Modifier.weight(1f)
        ) {
            val (statusColor, statusText) = when (event.status) {
                "Upcoming" -> AdminColors.Info to "Upcoming"
                "Ongoing" -> AdminColors.Warning to "Ongoing"
                "Completed" -> AdminColors.Success to "Completed"
                "Cancelled" -> AdminColors.Danger to "Cancelled"
                else -> AdminColors.TextSecondary to event.status
            }
            
            Surface(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.padding(
                        horizontal = AdminDimensions.SpaceSmall,
                        vertical = AdminDimensions.SpaceExtraSmall
                    )
                )
            }
        }
        
        // Actions
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(
                onClick = { /* Handle view */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = "View",
                    tint = AdminColors.Info
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle force cancel */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Cancel,
                    contentDescription = "Force Cancel",
                    tint = AdminColors.Danger
                )
            }
        }
    }
}

// Helper function to format date
fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateString
    }
}

// Data Models
data class Event(
    val id: String,
    val title: String,
    val type: String,
    val date: String,
    val organizer: String,
    val client: String,
    val status: String,
    val budget: Double,
    val vendorsAssigned: Int
)

// Sample Data
fun getSampleEvents(): List<Event> {
    return listOf(
        Event(
            id = "EV-2024-001",
            title = "Corporate Annual Gala",
            type = "Corporate",
            date = "2024-06-15",
            organizer = "EventCraft Solutions",
            client = "TechCorp Inc.",
            status = "Upcoming",
            budget = 500000.0,
            vendorsAssigned = 8
        ),
        Event(
            id = "EV-2024-002",
            title = "Wedding Anniversary Celebration",
            type = "Wedding",
            date = "2024-05-20",
            organizer = "Royal Events",
            client = "Mr. & Mrs. Sharma",
            status = "Ongoing",
            budget = 125000.0,
            vendorsAssigned = 5
        ),
        Event(
            id = "EV-2024-003",
            title = "Product Launch Conference",
            type = "Conference",
            date = "2024-04-10",
            organizer = "EventCraft Solutions",
            client = "InnovateTech",
            status = "Completed",
            budget = 750000.0,
            vendorsAssigned = 12
        ),
        Event(
            id = "EV-2024-004",
            title = "Charity Fundraising Dinner",
            type = "Fundraiser",
            date = "2024-03-22",
            organizer = "Noble Affairs",
            client = "Helping Hands NGO",
            status = "Cancelled",
            budget = 300000.0,
            vendorsAssigned = 0
        ),
        Event(
            id = "EV-2024-005",
            title = "Music Festival",
            type = "Entertainment",
            date = "2024-07-05",
            organizer = "SoundWave Productions",
            client = "City Council",
            status = "Upcoming",
            budget = 2000000.0,
            vendorsAssigned = 25
        )
    )
}