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
@Suppress("OPT_IN_IS_NOT_ENABLED", "UNUSED_PARAMETER")
@Composable
fun NotificationCenterScreen(
    onBackPressed: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) } // 0: Send Notifications, 1: Campaign History
    
    val campaigns = remember { getSampleCampaigns() }
    val filteredCampaigns = campaigns.filter { campaign ->
        searchQuery.isEmpty() || 
        campaign.title.contains(searchQuery, ignoreCase = true) ||
        campaign.targetAudience.contains(searchQuery, ignoreCase = true)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Notification Center",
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
                        title = "Active Campaigns",
                        value = campaigns.count { it.status == "Active" }.toString(),
                        subtitle = "Currently running",
                        icon = Icons.Filled.Campaign,
                        color = AdminColors.Info
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Pending Delivery",
                        value = campaigns.sumOf { it.pendingRecipients }.toString(),
                        subtitle = "Yet to be sent",
                        icon = Icons.Filled.ScheduleSend,
                        color = AdminColors.Warning
                    )
                }
            }
            
            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search campaigns...") },
                    placeholder = { Text("Search by title or audience") },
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
            }
            
            // Tabbed Content
            item {
                Column {
                    // Tab Row
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = AdminColors.Surface
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = {
                                Text(
                                    text = "Send Notifications",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (selectedTab == 0) AdminColors.Primary else AdminColors.TextSecondary
                                    )
                                )
                            }
                        )
                        
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = {
                                Text(
                                    text = "Campaign History",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (selectedTab == 1) AdminColors.Primary else AdminColors.TextSecondary
                                    )
                                )
                            }
                        )
                    }
                    
                    // Tab Content
                    when (selectedTab) {
                        0 -> SendNotificationsTab()
                        1 -> CampaignHistoryTab(filteredCampaigns)
                    }
                }
            }
        }
    }
}

@Composable
fun SendNotificationsTab() {
    var notificationTitle by remember { mutableStateOf("") }
    var notificationMessage by remember { mutableStateOf("") }
    var selectedAudience by remember { mutableStateOf("All Users") }
    var notificationType by remember { mutableStateOf("In-App") }
    
    Card(
        colors = CardDefaults.cardColors(
            containerColor = AdminColors.CardBackground
        ),
        shape = RoundedCornerShape(AdminDimensions.CardCornerRadius),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AdminDimensions.CardPadding),
            verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
        ) {
            Text(
                text = "Create New Notification",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = AdminColors.TextPrimary
                )
            )
            
            // Title Field
            OutlinedTextField(
                value = notificationTitle,
                onValueChange = { notificationTitle = it },
                label = { Text("Notification Title") },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Message Field
            OutlinedTextField(
                value = notificationMessage,
                onValueChange = { notificationMessage = it },
                label = { Text("Message Content") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )
            
            // Audience Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
            ) {
                // Simplified dropdown implementation without ExposedDropdownMenuBox
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Target Audience",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                    Text(
                        text = selectedAudience,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = AdminDimensions.SpaceSmall)
                    )
                }
                
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Notification Type",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                    Text(
                        text = notificationType,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = AdminDimensions.SpaceSmall)
                    )
                }
            }
            
            // Schedule Options
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = AdminColors.Background
                ),
                shape = RoundedCornerShape(AdminDimensions.CardCornerRadius),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AdminDimensions.CardPadding),
                    verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    Text(
                        text = "Delivery Options",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = AdminColors.TextPrimary
                        )
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = true,
                            onCheckedChange = { /* Handle change */ }
                        )
                        Text(
                            text = "Send immediately",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = AdminColors.TextPrimary
                            )
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = false,
                            onCheckedChange = { /* Handle change */ }
                        )
                        Text(
                            text = "Schedule for later",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = AdminColors.TextPrimary
                            )
                        )
                    }
                }
            }
            
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = { /* Handle save draft */ },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminColors.Surface
                    ),
                    modifier = Modifier.padding(end = AdminDimensions.SpaceSmall)
                ) {
                    Text(
                        text = "Save Draft",
                        color = AdminColors.TextPrimary
                    )
                }
                
                Button(
                    onClick = { /* Handle send */ },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminColors.Primary
                    )
                ) {
                    Text(
                        text = "Send Notification",
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun CampaignHistoryTab(campaigns: List<Campaign>) {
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
                    text = "Campaign",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Audience",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = "Sent",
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
            
            // Campaign Rows
            if (campaigns.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AdminDimensions.SpaceLarge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No campaigns found",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                }
            } else {
                campaigns.forEachIndexed { index, campaign ->
                    CampaignRow(campaign = campaign)
                    if (index < campaigns.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
    }
}

@Composable
fun CampaignRow(campaign: Campaign) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Campaign Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = campaign.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = campaign.message.take(50) + if (campaign.message.length > 50) "..." else "",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Audience
        Text(
            text = campaign.targetAudience,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Sent Count
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${campaign.sentRecipients}/${campaign.totalRecipients}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = AdminColors.TextPrimary
                    )
                )
                LinearProgressIndicator(
                    progress = { (campaign.sentRecipients.toFloat() / campaign.totalRecipients.toFloat()).coerceIn(0f, 1f) },
                    color = AdminColors.Primary,
                    trackColor = AdminColors.Divider,
                    modifier = Modifier.fillMaxWidth(0.8f)
                )
            }
        }
        
        // Status
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val (statusColor, statusText) = when (campaign.status) {
                "Active" -> AdminColors.Info to "Active"
                "Completed" -> AdminColors.Success to "Completed"
                "Scheduled" -> AdminColors.Warning to "Scheduled"
                "Paused" -> AdminColors.Danger to "Paused"
                else -> AdminColors.TextSecondary to campaign.status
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
                onClick = { /* Handle pause/resume */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                val icon = if (campaign.status == "Active") Icons.Filled.Pause else Icons.Filled.PlayArrow
                val description = if (campaign.status == "Active") "Pause" else "Resume"
                Icon(
                    imageVector = icon,
                    contentDescription = description,
                    tint = AdminColors.Primary
                )
            }
        }
    }
}

// Data Models
data class Campaign(
    val id: String,
    val title: String,
    val message: String,
    val targetAudience: String,
    val notificationType: String,
    val sentRecipients: Int,
    val pendingRecipients: Int,
    val totalRecipients: Int,
    val status: String, // Active, Completed, Scheduled, Paused
    val scheduledDate: String?,
    val sentDate: String?
)

// Sample Data
fun getSampleCampaigns(): List<Campaign> {
    return listOf(
        Campaign(
            id = "CAMPAIGN-001",
            title = "Summer Sale Announcement",
            message = "Exciting deals on event planning services this summer!",
            targetAudience = "All Users",
            notificationType = "In-App",
            sentRecipients = 1240,
            pendingRecipients = 0,
            totalRecipients = 1240,
            status = "Completed",
            scheduledDate = null,
            sentDate = "2024-05-15"
        ),
        Campaign(
            id = "CAMPAIGN-002",
            title = "New Feature Launch",
            message = "We've launched a new vendor matching algorithm!",
            targetAudience = "Organizers",
            notificationType = "Push + Email",
            sentRecipients = 42,
            pendingRecipients = 45,
            totalRecipients = 87,
            status = "Active",
            scheduledDate = "2024-05-20",
            sentDate = "2024-05-18"
        ),
        Campaign(
            id = "CAMPAIGN-003",
            title = "Maintenance Notice",
            message = "Scheduled maintenance this weekend. Some features may be unavailable.",
            targetAudience = "All Users",
            notificationType = "Push",
            sentRecipients = 0,
            pendingRecipients = 1325,
            totalRecipients = 1325,
            status = "Scheduled",
            scheduledDate = "2024-05-25",
            sentDate = null
        ),
        Campaign(
            id = "CAMPAIGN-004",
            title = "Feedback Request",
            message = "Help us improve by sharing your experience with our platform.",
            targetAudience = "Clients",
            notificationType = "Email",
            sentRecipients = 850,
            pendingRecipients = 0,
            totalRecipients = 850,
            status = "Completed",
            scheduledDate = null,
            sentDate = "2024-05-10"
        )
    )
}