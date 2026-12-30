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
import androidx.compose.ui.unit.dp
import com.eventura.app.ui.theme.admin.AdminColors
import com.eventura.app.ui.theme.admin.AdminDimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersManagementScreen(
    onBackPressed: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedUserType by remember { mutableStateOf("All") }
    var selectedStatus by remember { mutableStateOf("All") }
    
    val users = remember { getSampleUsers() }
    val filteredUsers = users.filter { user ->
        (searchQuery.isEmpty() || 
         user.name.contains(searchQuery, ignoreCase = true) ||
         user.email.contains(searchQuery, ignoreCase = true)) &&
        (selectedUserType == "All" || user.type == selectedUserType) &&
        (selectedStatus == "All" || user.status == selectedStatus)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "User Management",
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
                        label = { Text("Search users...") },
                        placeholder = { Text("Search by name or email") },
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
                        // User Type Filter - Simplified dropdown implementation
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "User Type",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = AdminColors.TextSecondary
                                )
                            )
                            Text(
                                text = selectedUserType,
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
            
            // Users Table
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
                                text = "Name",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = "Type",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Email",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                ),
                                modifier = Modifier.weight(2f)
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
                        
                        // User Rows
                        if (filteredUsers.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AdminDimensions.SpaceLarge),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No users found",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = AdminColors.TextSecondary
                                    )
                                )
                            }
                        } else {
                            filteredUsers.forEachIndexed { index, user ->
                                UserRow(user = user)
                                if (index < filteredUsers.size - 1) {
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
fun UserRow(user: User) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Name
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = user.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
            Text(
                text = user.phone,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Type
        Text(
            text = user.type,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1f)
        )
        
        // Email
        Text(
            text = user.email,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(2f)
        )
        
        // Status
        Box(
            modifier = Modifier.weight(1f)
        ) {
            val (statusColor, statusText) = when (user.status) {
                "Active" -> AdminColors.Success to "Active"
                "Suspended" -> AdminColors.Danger to "Suspended"
                "Pending" -> AdminColors.Warning to "Pending"
                "Blocked" -> AdminColors.Danger to "Blocked"
                else -> AdminColors.TextSecondary to user.status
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
                onClick = { /* Handle edit */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = AdminColors.Primary
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle suspend/block */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Block,
                    contentDescription = "Block/Suspend",
                    tint = AdminColors.Danger
                )
            }
        }
    }
}

// Data Models
data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val type: String,
    val status: String,
    val joinDate: String,
    val eventsCount: Int = 0,
    val revenueGenerated: Double = 0.0
)

// Sample Data
fun getSampleUsers(): List<User> {
    return listOf(
        User(
            id = "1",
            name = "John Smith",
            email = "john.smith@example.com",
            phone = "+91-9876543210",
            type = "Organizer",
            status = "Active",
            joinDate = "2024-01-15",
            eventsCount = 24,
            revenueGenerated = 1250000.0
        ),
        User(
            id = "2",
            name = "Sarah Johnson",
            email = "sarah.j@example.com",
            phone = "+91-9876543211",
            type = "Client",
            status = "Active",
            joinDate = "2024-02-20",
            eventsCount = 8,
            revenueGenerated = 0.0
        ),
        User(
            id = "3",
            name = "Elite Catering Co.",
            email = "info@elitecatering.com",
            phone = "+91-9876543212",
            type = "Vendor",
            status = "Suspended",
            joinDate = "2024-03-10",
            eventsCount = 42
        ),
        User(
            id = "4",
            name = "Michael Brown",
            email = "michael.brown@example.com",
            phone = "+91-9876543213",
            type = "Organizer",
            status = "Pending",
            joinDate = "2024-04-05",
            eventsCount = 0
        ),
        User(
            id = "5",
            name = "Priya Sharma",
            email = "priya.sharma@example.com",
            phone = "+91-9876543214",
            type = "Client",
            status = "Blocked",
            joinDate = "2024-05-12",
            eventsCount = 3
        )
    )
}