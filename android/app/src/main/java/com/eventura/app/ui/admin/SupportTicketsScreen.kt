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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportTicketsScreen(
    onBackPressed: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedPriorityFilter by remember { mutableStateOf("All") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    
    val tickets = remember { getSampleSupportTickets() }
    val filteredTickets = tickets.filter { ticket ->
        (searchQuery.isEmpty() || 
         ticket.subject.contains(searchQuery, ignoreCase = true) ||
         ticket.requesterName.contains(searchQuery, ignoreCase = true)) &&
        (selectedPriorityFilter == "All" || ticket.priority == selectedPriorityFilter) &&
        (selectedStatusFilter == "All" || ticket.status == selectedStatusFilter)
    }
    
    val stats = remember { calculateTicketStats(tickets) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Support Tickets",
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
            // Stats Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Open Tickets",
                        value = stats.open.toString(),
                        subtitle = "Awaiting response",
                        icon = Icons.Filled.NewReleases,
                        color = AdminColors.Warning
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Overdue Tickets",
                        value = stats.overdue.toString(),
                        subtitle = "Past SLA deadline",
                        icon = Icons.Filled.AccessTime,
                        color = AdminColors.Danger
                    )
                }
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Avg. Response Time",
                        value = "${stats.avgResponseTime} hrs",
                        subtitle = "Current period",
                        icon = Icons.Filled.Timer,
                        color = AdminColors.Info
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Resolution Rate",
                        value = "${stats.resolutionRate}%",
                        subtitle = "This month",
                        icon = Icons.Filled.CheckCircle,
                        color = AdminColors.Success
                    )
                }
            }
            
            // Filters and Search
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
                ) {
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search tickets...") },
                        placeholder = { Text("Search by subject or requester") },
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
                    
                    // Priority and Status Filters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                    ) {
                        // Priority Filter - Simplified dropdown implementation
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Priority",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = AdminColors.TextSecondary
                                )
                            )
                            Text(
                                text = selectedPriorityFilter,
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
                                text = selectedStatusFilter,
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
            
            // Tickets List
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
                                text = "Requester",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = "Subject",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = "Priority",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Text(
                                text = "Status",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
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
                        
                        // Ticket Rows
                        if (filteredTickets.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AdminDimensions.SpaceLarge),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No tickets found",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = AdminColors.TextSecondary
                                    )
                                )
                            }
                        } else {
                            filteredTickets.forEachIndexed { index, ticket ->
                                TicketRow(ticket = ticket)
                                if (index < filteredTickets.size - 1) {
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
fun TicketRow(ticket: SupportTicket) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Requester Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = ticket.requesterName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = ticket.requesterEmail,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Subject
        Text(
            text = ticket.subject,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(2f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Priority
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val (priorityColor, priorityText) = when (ticket.priority) {
                "High" -> AdminColors.Danger to "High"
                "Medium" -> AdminColors.Warning to "Medium"
                "Low" -> AdminColors.Info to "Low"
                else -> AdminColors.TextSecondary to ticket.priority
            }
            
            Surface(
                color = priorityColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = priorityText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = priorityColor,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.padding(
                        horizontal = AdminDimensions.SpaceSmall,
                        vertical = AdminDimensions.SpaceExtraSmall
                    )
                )
            }
        }
        
        // Status
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val (statusColor, statusText) = when (ticket.status) {
                "Open" -> AdminColors.Warning to "Open"
                "In Progress" -> AdminColors.Info to "In Progress"
                "Resolved" -> AdminColors.Success to "Resolved"
                "Closed" -> AdminColors.TextSecondary to "Closed"
                else -> AdminColors.TextSecondary to ticket.status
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
                onClick = { /* Handle view details */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = "View Details",
                    tint = AdminColors.Info
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle assign */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.AssignmentInd,
                    contentDescription = "Assign",
                    tint = AdminColors.Primary
                )
            }
        }
    }
}

// Data Models
data class SupportTicket(
    val id: String,
    val requesterName: String,
    val requesterEmail: String,
    val subject: String,
    val description: String,
    val priority: String, // High, Medium, Low
    val status: String, // Open, In Progress, Resolved, Closed
    val createdAt: String,
    val updatedAt: String,
    val assignedTo: String?,
    val slaDeadline: String?,
    val responseTime: Int?, // in hours
    val resolutionTime: Int? // in hours
)

data class TicketStats(
    val open: Int,
    val overdue: Int,
    val avgResponseTime: Int,
    val resolutionRate: Int
)

// Helper Functions
fun calculateTicketStats(tickets: List<SupportTicket>): TicketStats {
    val openTickets = tickets.count { it.status == "Open" }
    val overdueTickets = tickets.count { 
        it.slaDeadline != null && 
        it.status in listOf("Open", "In Progress") &&
        isOverdue(it.slaDeadline)
    }
    val avgResponseTime = tickets.filter { it.responseTime != null }
        .mapNotNull { it.responseTime }
        .average().toInt() // Fixed: Convert Double to Int directly
    val resolvedTickets = tickets.count { it.status == "Resolved" }
    val totalClosedTickets = tickets.count { it.status in listOf("Resolved", "Closed") }
    val resolutionRate = if (totalClosedTickets > 0) {
        (resolvedTickets.toDouble() / totalClosedTickets * 100).toInt()
    } else 0
    
    return TicketStats(
        open = openTickets,
        overdue = overdueTickets,
        avgResponseTime = avgResponseTime,
        resolutionRate = resolutionRate
    )
}

fun isOverdue(deadline: String): Boolean {
    // Simple implementation - in real app, compare with current date
    return false
}

// Sample Data
fun getSampleSupportTickets(): List<SupportTicket> {
    return listOf(
        SupportTicket(
            id = "TICKET-001",
            requesterName = "Priya Sharma",
            requesterEmail = "priya.sharma@example.com",
            subject = "Unable to access vendor dashboard",
            description = "Getting 403 Forbidden error when trying to access vendor management section.",
            priority = "High",
            status = "Open",
            createdAt = "2024-05-18T10:30:00",
            updatedAt = "2024-05-18T10:30:00",
            assignedTo = null,
            slaDeadline = "2024-05-19T10:30:00",
            responseTime = null,
            resolutionTime = null
        ),
        SupportTicket(
            id = "TICKET-002",
            requesterName = "Rahul Verma",
            requesterEmail = "rahul.verma@example.com",
            subject = "Payment not reflected in account",
            description = "Made payment for event booking but amount not showing in transaction history.",
            priority = "Medium",
            status = "In Progress",
            createdAt = "2024-05-17T14:15:00",
            updatedAt = "2024-05-18T09:45:00",
            assignedTo = "Support Agent A",
            slaDeadline = "2024-05-20T14:15:00",
            responseTime = 2,
            resolutionTime = null
        ),
        SupportTicket(
            id = "TICKET-003",
            requesterName = "Anjali Mehta",
            requesterEmail = "anjali.mehta@example.com",
            subject = "Event calendar synchronization issue",
            description = "Calendar events not syncing properly with Google Calendar integration.",
            priority = "Low",
            status = "Resolved",
            createdAt = "2024-05-16T11:20:00",
            updatedAt = "2024-05-17T16:45:00",
            assignedTo = "Support Agent B",
            slaDeadline = "2024-05-23T11:20:00",
            responseTime = 4,
            resolutionTime = 29
        ),
        SupportTicket(
            id = "TICKET-004",
            requesterName = "Vikram Singh",
            requesterEmail = "vikram.singh@example.com",
            subject = "Vendor profile not updating",
            description = "Changes to vendor profile information are not saving properly.",
            priority = "High",
            status = "Open",
            createdAt = "2024-05-18T08:45:00",
            updatedAt = "2024-05-18T08:45:00",
            assignedTo = null,
            slaDeadline = "2024-05-19T08:45:00",
            responseTime = null,
            resolutionTime = null
        ),
        SupportTicket(
            id = "TICKET-005",
            requesterName = "Sneha Reddy",
            requesterEmail = "sneha.reddy@example.com",
            subject = "Invoice generation error",
            description = "Error occurred while generating invoice for completed event.",
            priority = "Medium",
            status = "Closed",
            createdAt = "2024-05-15T13:30:00",
            updatedAt = "2024-05-16T11:20:00",
            assignedTo = "Support Agent C",
            slaDeadline = "2024-05-22T13:30:00",
            responseTime = 3,
            resolutionTime = 22
        )
    )
}