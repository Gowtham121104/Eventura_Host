package com.eventura.app.ui.organizer.vendors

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventura.app.data.models.organizer.Vendor
import com.eventura.app.data.models.organizer.VendorCategory
import com.eventura.app.data.models.organizer.AvailabilityStatus
import com.eventura.app.ui.theme.organizer.OrganizerColors
import java.text.SimpleDateFormat
import java.util.*

/**
 * Assigned Events Screen - Shows vendor assignments to events
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignedEventsScreen(
    onBackPressed: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    
    val vendorAssignments = remember { getSampleVendorAssignments() }
    val filteredAssignments = vendorAssignments.filter { assignment ->
        searchQuery.isEmpty() || 
        assignment.vendorName.contains(searchQuery, ignoreCase = true) ||
        assignment.eventName.contains(searchQuery, ignoreCase = true) ||
        assignment.vendorService.contains(searchQuery, ignoreCase = true)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Assigned Vendors",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = OrganizerColors.TextPrimary
                        )
                    )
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search and Filter Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search assignments...") },
                        placeholder = { Text("Search by vendor, event, or service") },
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
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Filter Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = { /* TODO: Implement filter */ },
                            label = { Text("Event Name", style = MaterialTheme.typography.bodySmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OrganizerColors.Accent,
                                selectedLabelColor = OrganizerColors.BackgroundDark
                            )
                        )
                        FilterChip(
                            selected = false,
                            onClick = { /* TODO: Implement filter */ },
                            label = { Text("Event Date", style = MaterialTheme.typography.bodySmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OrganizerColors.Info,
                                selectedLabelColor = OrganizerColors.BackgroundDark
                            )
                        )
                        FilterChip(
                            selected = false,
                            onClick = { /* TODO: Implement filter */ },
                            label = { Text("Service Type", style = MaterialTheme.typography.bodySmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OrganizerColors.EventUpcoming,
                                selectedLabelColor = OrganizerColors.BackgroundDark
                            )
                        )
                    }
                }
            }
            
            // Assignment List - Table Layout
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = OrganizerColors.SurfaceDark
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Vendor",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OrganizerColors.TextPrimary
                                ),
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = "Service",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OrganizerColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1.5f)
                            )
                            Text(
                                text = "Event",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OrganizerColors.TextPrimary
                                ),
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = "Status",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OrganizerColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        Divider(color = OrganizerColors.TextSecondary.copy(alpha = 0.2f))
                        
                        // Table Rows
                        filteredAssignments.forEachIndexed { index, assignment ->
                            VendorAssignmentRow(assignment = assignment)
                            if (index < filteredAssignments.size - 1) {
                                Divider(color = OrganizerColors.TextSecondary.copy(alpha = 0.1f))
                            }
                        }
                    }
                }
            }
            
            // Empty State
            if (filteredAssignments.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                Icons.Filled.Event,
                                contentDescription = null,
                                tint = OrganizerColors.TextSecondary.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = "No vendor assignments found",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = OrganizerColors.TextPrimary
                                )
                            )
                            Text(
                                text = "Try adjusting your search or filters",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = OrganizerColors.TextSecondary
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
 * Vendor Assignment Row - Table row for assignment data
 */
@Composable
fun VendorAssignmentRow(assignment: VendorAssignment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Vendor Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = assignment.vendorName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = OrganizerColors.TextPrimary
                )
            )
            Text(
                text = assignment.vendorPhone,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = OrganizerColors.TextSecondary
                )
            )
        }
        
        // Service Type
        Text(
            text = assignment.vendorService,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = OrganizerColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f)
        )
        
        // Event Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = assignment.eventName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextPrimary
                )
            )
            Text(
                text = assignment.eventDate,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = OrganizerColors.TextSecondary
                )
            )
        }
        
        // Status Badge
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            val (statusColor, statusText) = when (assignment.status) {
                "Confirmed" -> OrganizerColors.EventUpcoming to "Confirmed"
                "In Progress" -> OrganizerColors.Info to "In Progress"
                "Completed" -> OrganizerColors.EventCompleted to "Completed"
                else -> OrganizerColors.TextSecondary to assignment.status
            }
            
            Surface(
                color = statusColor.copy(alpha = 0.2f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * Vendor Assignment Data Model
 */
data class VendorAssignment(
    val vendorName: String,
    val vendorPhone: String,
    val vendorService: String,
    val eventName: String,
    val eventDate: String,
    val eventVenue: String,
    val status: String
)

// Sample data
fun getSampleVendorAssignments(): List<VendorAssignment> {
    return listOf(
        VendorAssignment(
            vendorName = "Elite Catering Co.",
            vendorPhone = "+91-9876543210",
            vendorService = "Catering",
            eventName = "Smith Wedding",
            eventDate = "Dec 15, 2024",
            eventVenue = "Grand Palace",
            status = "Confirmed"
        ),
        VendorAssignment(
            vendorName = "Capture Moments",
            vendorPhone = "+91-9876543211",
            vendorService = "Photography",
            eventName = "Tech Conference",
            eventDate = "Dec 20, 2024",
            eventVenue = "Convention Center",
            status = "In Progress"
        ),
        VendorAssignment(
            vendorName = "Royal Decorators",
            vendorPhone = "+91-9876543212",
            vendorService = "Decoration",
            eventName = "Birthday Bash",
            eventDate = "Dec 18, 2024",
            eventVenue = "Banquet Hall",
            status = "Confirmed"
        ),
        VendorAssignment(
            vendorName = "Sound Wave DJs",
            vendorPhone = "+91-9876543213",
            vendorService = "DJ",
            eventName = "Corporate Gala",
            eventDate = "Jan 5, 2025",
            eventVenue = "Hotel Grand",
            status = "Completed"
        ),
        VendorAssignment(
            vendorName = "Glamour Makeup",
            vendorPhone = "+91-9876543214",
            vendorService = "Makeup",
            eventName = "Anniversary Party",
            eventDate = "Jan 12, 2025",
            eventVenue = "Resort Villa",
            status = "Confirmed"
        )
    )
}