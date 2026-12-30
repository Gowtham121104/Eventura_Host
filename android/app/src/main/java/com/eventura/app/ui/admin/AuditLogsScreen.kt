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
fun AuditLogsScreen(
    onBackPressed: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedUserFilter by remember { mutableStateOf("All") }
    var selectedActionFilter by remember { mutableStateOf("All") }
    
    val auditLogs = remember { getSampleAuditLogs() }
    val filteredLogs = auditLogs.filter { log ->
        (searchQuery.isEmpty() || 
         log.action.contains(searchQuery, ignoreCase = true) ||
         log.userName.contains(searchQuery, ignoreCase = true)) &&
        (selectedUserFilter == "All" || log.userName == selectedUserFilter) &&
        (selectedActionFilter == "All" || log.actionType == selectedActionFilter)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Audit Logs",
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
                actions = {
                    IconButton(onClick = { /* Handle export */ }) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = "Export Logs",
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
            // Summary Stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Total Actions",
                        value = auditLogs.size.toString(),
                        subtitle = "Logged activities",
                        icon = Icons.Filled.List,
                        color = AdminColors.Primary
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Security Alerts",
                        value = auditLogs.count { it.isSecurityAlert }.toString(),
                        subtitle = "Potential threats",
                        icon = Icons.Filled.Security,
                        color = AdminColors.Danger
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
                        label = { Text("Search logs...") },
                        placeholder = { Text("Search by action or user") },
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
                    
                    // User and Action Filters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = false,
                            onExpandedChange = { /* Handle dropdown */ }
                        ) {
                            OutlinedTextField(
                                readOnly = true,
                                value = selectedUserFilter,
                                onValueChange = { /* Handle value change */ },
                                label = { Text("User") },
                                trailingIcon = {
                                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ExposedDropdownMenu(
                                expanded = false,
                                onDismissRequest = { /* Handle dismiss */ }
                            ) {
                                // Dropdown items would go here
                            }
                        }
                        
                        ExposedDropdownMenuBox(
                            expanded = false,
                            onExpandedChange = { /* Handle dropdown */ }
                        ) {
                            OutlinedTextField(
                                readOnly = true,
                                value = selectedActionFilter,
                                onValueChange = { /* Handle value change */ },
                                label = { Text("Action Type") },
                                trailingIcon = {
                                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ExposedDropdownMenu(
                                expanded = false,
                                onDismissRequest = { /* Handle dismiss */ }
                            ) {
                                // Dropdown items would go here
                            }
                        }
                    }
                }
            }
            
            // Audit Logs List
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
                                text = "User",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = "Action",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = "Timestamp",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1.5f)
                            )
                            Text(
                                text = "IP Address",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1.5f)
                            )
                        }
                        
                        Divider(color = AdminColors.Divider)
                        
                        // Log Rows
                        if (filteredLogs.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AdminDimensions.SpaceLarge),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No audit logs found",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = AdminColors.TextSecondary
                                    )
                                )
                            }
                        } else {
                            filteredLogs.forEachIndexed { index, log ->
                                LogRow(log = log)
                                if (index < filteredLogs.size - 1) {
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
fun LogRow(log: AuditLog) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // User Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = log.userName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = log.userRole,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Action
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = log.action,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (log.isSecurityAlert) AdminColors.Danger else AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (log.details.isNotEmpty()) {
                Text(
                    text = log.details,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = AdminColors.TextSecondary
                    )
                )
            }
        }
        
        // Timestamp
        Text(
            text = formatDateTime(log.timestamp),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f)
        )
        
        // IP Address
        Text(
            text = log.ipAddress,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f)
        )
    }
}

// Helper function to format datetime
fun formatDateTime(dateTimeString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault())
        val date = inputFormat.parse(dateTimeString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateTimeString
    }
}

// Data Models
data class AuditLog(
    val id: String,
    val userName: String,
    val userRole: String,
    val action: String,
    val actionType: String, // CREATE, UPDATE, DELETE, LOGIN, SECURITY
    val details: String,
    val timestamp: String,
    val ipAddress: String,
    val userAgent: String,
    val isSecurityAlert: Boolean
)

// Sample Data
fun getSampleAuditLogs(): List<AuditLog> {
    return listOf(
        AuditLog(
            id = "LOG-001",
            userName = "John Smith",
            userRole = "Super Admin",
            action = "Deleted user account",
            actionType = "DELETE",
            details = "Deleted user ID: USER-12345",
            timestamp = "2024-05-18T14:30:22",
            ipAddress = "192.168.1.105",
            userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/124.0.0.0",
            isSecurityAlert = false
        ),
        AuditLog(
            id = "LOG-002",
            userName = "Sarah Johnson",
            userRole = "Finance Admin",
            action = "Processed payout request",
            actionType = "UPDATE",
            details = "Payout ID: PAYOUT-7890 approved for ₹45,000",
            timestamp = "2024-05-18T13:45:17",
            ipAddress = "203.45.67.89",
            userAgent = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) Safari/605.1.15",
            isSecurityAlert = false
        ),
        AuditLog(
            id = "LOG-003",
            userName = "Michael Brown",
            userRole = "Support Admin",
            action = "Suspicious login attempt",
            actionType = "SECURITY",
            details = "Failed login from unusual location",
            timestamp = "2024-05-18T12:20:45",
            ipAddress = "185.132.189.10",
            userAgent = "Mozilla/5.0 (Unknown; Linux x86_64) AppleWebKit/537.36",
            isSecurityAlert = true
        ),
        AuditLog(
            id = "LOG-004",
            userName = "Emily Davis",
            userRole = "Moderator",
            action = "Updated event status",
            actionType = "UPDATE",
            details = "Event ID: EV-2024-001 marked as completed",
            timestamp = "2024-05-18T11:55:33",
            ipAddress = "192.168.1.203",
            userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Edge/124.0.0.0",
            isSecurityAlert = false
        ),
        AuditLog(
            id = "LOG-005",
            userName = "John Smith",
            userRole = "Super Admin",
            action = "Modified system settings",
            actionType = "UPDATE",
            details = "Changed platform commission rate from 15% to 12%",
            timestamp = "2024-05-18T10:15:18",
            ipAddress = "192.168.1.105",
            userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/124.0.0.0",
            isSecurityAlert = false
        ),
        AuditLog(
            id = "LOG-006",
            userName = "Unknown User",
            userRole = "N/A",
            action = "Multiple failed login attempts",
            actionType = "SECURITY",
            details = "5 failed attempts detected in 2 minutes",
            timestamp = "2024-05-18T09:30:44",
            ipAddress = "104.28.29.107",
            userAgent = "Mozilla/5.0 (Unknown) AppleWebKit/537.36",
            isSecurityAlert = true
        ),
        AuditLog(
            id = "LOG-007",
            userName = "Priya Sharma",
            userRole = "Support Admin",
            action = "Resolved support ticket",
            actionType = "UPDATE",
            details = "Ticket ID: TICKET-003 marked as resolved",
            timestamp = "2024-05-18T08:45:29",
            ipAddress = "115.98.76.54",
            userAgent = "Mozilla/5.0 (Linux; Android 13) Chrome/124.0.0.0 Mobile",
            isSecurityAlert = false
        ),
        AuditLog(
            id = "LOG-008",
            userName = "Rahul Verma",
            userRole = "Limited Admin",
            action = "Viewed financial reports",
            actionType = "READ",
            details = "Accessed revenue analytics dashboard",
            timestamp = "2024-05-18T07:20:11",
            ipAddress = "49.205.123.87",
            userAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_4 like Mac OS X) Version/17.4 Mobile/15E148 Safari/604.1",
            isSecurityAlert = false
        )
    )
}