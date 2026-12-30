package com.eventura.app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun AdminDashboardScreen(
    onLogout: () -> Unit = {},
    onNavigateToUsers: () -> Unit = {},
    onNavigateToEvents: () -> Unit = {},
    onNavigateToFinancial: () -> Unit = {},
    onNavigateToVerification: () -> Unit = {},
    onNavigateToContent: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToSupport: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    onNavigateToAudit: () -> Unit = {}
) {
    // Sample data - replace with actual ViewModel data
    val platformStats = remember { getSamplePlatformStats() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Eventura Admin Dashboard",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = AdminColors.TextPrimary
                            )
                        )
                        Text(
                            text = "Platform Overview & Management",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = AdminColors.TextSecondary
                            )
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Filled.Logout,
                            contentDescription = "Logout",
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
            // Platform Overview Section
            item {
                PlatformOverviewSection(platformStats)
            }
            
            // Quick Actions Grid
            item {
                QuickActionsGrid(
                    onNavigateToUsers = onNavigateToUsers,
                    onNavigateToEvents = onNavigateToEvents,
                    onNavigateToFinancial = onNavigateToFinancial,
                    onNavigateToVerification = onNavigateToVerification,
                    onNavigateToContent = onNavigateToContent,
                    onNavigateToNotifications = onNavigateToNotifications,
                    onNavigateToSettings = onNavigateToSettings,
                    onNavigateToSupport = onNavigateToSupport,
                    onNavigateToAnalytics = onNavigateToAnalytics,
                    onNavigateToAudit = onNavigateToAudit
                )
            }
            
            // Recent Activity Timeline
            item {
                RecentActivityTimeline()
            }
        }
    }
}

@Composable
fun PlatformOverviewSection(stats: PlatformStats) {
    Column(
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
    ) {
        Text(
            text = "Platform Overview",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AdminColors.TextPrimary
            )
        )
        
        // Stats Cards Grid
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Total Users",
                        value = "${stats.totalClients + stats.totalOrganizers + stats.totalVendors}",
                        subtitle = "Clients: ${stats.totalClients} | Organizers: ${stats.totalOrganizers} | Vendors: ${stats.totalVendors}",
                        icon = Icons.Filled.People,
                        color = AdminColors.Primary
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Total Events",
                        value = stats.totalEvents.toString(),
                        subtitle = "Upcoming: ${stats.upcomingEvents} | Ongoing: ${stats.ongoingEvents} | Completed: ${stats.completedEvents} | Cancelled: ${stats.cancelledEvents}",
                        icon = Icons.Filled.Event,
                        color = AdminColors.Secondary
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
                        title = "Platform Revenue",
                        value = "₹${String.format("%,.0f", stats.platformRevenue)}",
                        subtitle = "Today: ₹${String.format("%,.0f", stats.todayRevenue)} | Month: ₹${String.format("%,.0f", stats.monthRevenue)} | Year: ₹${String.format("%,.0f", stats.yearRevenue)}",
                        icon = Icons.Filled.AttachMoney,
                        color = AdminColors.Accent
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Pending Approvals",
                        value = stats.pendingApprovals.toString(),
                        subtitle = "Organizers: ${stats.pendingOrganizerApprovals} | Vendors: ${stats.pendingVendorApprovals} | KYC: ${stats.pendingKYC}",
                        icon = Icons.Filled.Pending,
                        color = AdminColors.Warning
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
                        title = "Support Tickets",
                        value = stats.openSupportTickets.toString(),
                        subtitle = "High: ${stats.highPriorityTickets} | Medium: ${stats.mediumPriorityTickets} | Low: ${stats.lowPriorityTickets}",
                        icon = Icons.Filled.Support,
                        color = AdminColors.Info
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "System Health",
                        value = if (stats.systemHealthy) "Healthy" else "Issues Detected",
                        subtitle = "API Status: ${if (stats.apiStatus) "Online" else "Offline"} | Error Logs: ${stats.errorLogCount}",
                        icon = if (stats.systemHealthy) Icons.Filled.CheckCircle else Icons.Filled.Error,
                        color = if (stats.systemHealthy) AdminColors.Success else AdminColors.Danger
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = AdminColors.CardBackground
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(AdminDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AdminDimensions.CardPadding)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(AdminDimensions.IconSizeLarge)
                )
                Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(AdminDimensions.SpaceSmall))
            
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = AdminColors.TextPrimary
                )
            )
            
            Spacer(modifier = Modifier.height(AdminDimensions.SpaceExtraSmall))
            
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
    }
}

@Composable
fun QuickActionsGrid(
    onNavigateToUsers: () -> Unit,
    onNavigateToEvents: () -> Unit,
    onNavigateToFinancial: () -> Unit,
    onNavigateToVerification: () -> Unit,
    onNavigateToContent: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToSupport: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToAudit: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
    ) {
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AdminColors.TextPrimary
            )
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    ActionCard(
                        modifier = Modifier.weight(1f),
                        title = "User Management",
                        icon = Icons.Filled.People,
                        color = AdminColors.Primary,
                        onClick = onNavigateToUsers
                    )
                    
                    ActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Events Oversight",
                        icon = Icons.Filled.Event,
                        color = AdminColors.Secondary,
                        onClick = onNavigateToEvents
                    )
                }
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    ActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Financial Management",
                        icon = Icons.Filled.AttachMoney,
                        color = AdminColors.Accent,
                        onClick = onNavigateToFinancial
                    )
                    
                    ActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Verification & Compliance",
                        icon = Icons.Filled.Verified,
                        color = AdminColors.Info,
                        onClick = onNavigateToVerification
                    )
                }
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    ActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Content Moderation",
                        icon = Icons.Filled.ContentPaste,
                        color = AdminColors.Warning,
                        onClick = onNavigateToContent
                    )
                    
                    ActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Notification Center",
                        icon = Icons.Filled.Notifications,
                        color = AdminColors.Danger,
                        onClick = onNavigateToNotifications
                    )
                }
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    ActionCard(
                        modifier = Modifier.weight(1f),
                        title = "System Settings",
                        icon = Icons.Filled.Settings,
                        color = AdminColors.PrimaryVariant,
                        onClick = onNavigateToSettings
                    )
                    
                    ActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Support Tickets",
                        icon = Icons.Filled.Support,
                        color = AdminColors.SecondaryVariant,
                        onClick = onNavigateToSupport
                    )
                }
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    ActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Platform Analytics",
                        icon = Icons.Filled.Analytics,
                        color = AdminColors.AccentVariant,
                        onClick = onNavigateToAnalytics
                    )
                    
                    ActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Audit Logs",
                        icon = Icons.Filled.History,
                        color = AdminColors.InfoVariant,
                        onClick = onNavigateToAudit
                    )
                }
            }
        }
    }
}

@Composable
fun ActionCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = AdminColors.CardBackground
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(AdminDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AdminDimensions.CardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(AdminDimensions.IconSizeExtraLarge)
            )
            
            Spacer(modifier = Modifier.height(AdminDimensions.SpaceSmall))
            
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun RecentActivityTimeline() {
    Column(
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
    ) {
        Text(
            text = "Recent Activity",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AdminColors.TextPrimary
            )
        )
        
        Card(
            colors = CardDefaults.cardColors(
                containerColor = AdminColors.CardBackground
            ),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(AdminDimensions.CardCornerRadius)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AdminDimensions.CardPadding)
            ) {
                // Sample activity items
                ActivityItem(
                    icon = Icons.Filled.PersonAdd,
                    title = "New organizer registered",
                    description = "EventCraft Solutions Pvt. Ltd.",
                    time = "2 minutes ago",
                    color = AdminColors.Success
                )
                
                Divider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AdminDimensions.SpaceSmall),
                    color = AdminColors.Divider
                )
                
                ActivityItem(
                    icon = Icons.Filled.Payment,
                    title = "Payout request approved",
                    description = "₹45,000 to Elite Catering Co.",
                    time = "15 minutes ago",
                    color = AdminColors.Info
                )
                
                Divider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AdminDimensions.SpaceSmall),
                    color = AdminColors.Divider
                )
                
                ActivityItem(
                    icon = Icons.Filled.Report,
                    title = "Support ticket created",
                    description = "Client complaint about vendor service",
                    time = "1 hour ago",
                    color = AdminColors.Warning
                )
                
                Divider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AdminDimensions.SpaceSmall),
                    color = AdminColors.Divider
                )
                
                ActivityItem(
                    icon = Icons.Filled.VerifiedUser,
                    title = "KYC verification completed",
                    description = "Vendor: Royal Decorators",
                    time = "2 hours ago",
                    color = AdminColors.Success
                )
            }
        }
    }
}

@Composable
fun ActivityItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    time: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = color.copy(alpha = 0.1f),
                    shape = androidx.compose.foundation.shape.CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(AdminDimensions.SpaceMedium))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        Text(
            text = time,
            style = MaterialTheme.typography.bodySmall.copy(
                color = AdminColors.TextSecondary
            )
        )
    }
}

// Data Models
data class PlatformStats(
    val totalClients: Int,
    val totalOrganizers: Int,
    val totalVendors: Int,
    val totalEvents: Int,
    val upcomingEvents: Int,
    val ongoingEvents: Int,
    val completedEvents: Int,
    val cancelledEvents: Int,
    val platformRevenue: Double,
    val todayRevenue: Double,
    val monthRevenue: Double,
    val yearRevenue: Double,
    val pendingApprovals: Int,
    val pendingOrganizerApprovals: Int,
    val pendingVendorApprovals: Int,
    val pendingKYC: Int,
    val openSupportTickets: Int,
    val highPriorityTickets: Int,
    val mediumPriorityTickets: Int,
    val lowPriorityTickets: Int,
    val systemHealthy: Boolean,
    val apiStatus: Boolean,
    val errorLogCount: Int
)

// Sample Data
fun getSamplePlatformStats(): PlatformStats {
    return PlatformStats(
        totalClients = 1240,
        totalOrganizers = 87,
        totalVendors = 215,
        totalEvents = 328,
        upcomingEvents = 42,
        ongoingEvents = 18,
        completedEvents = 215,
        cancelledEvents = 53,
        platformRevenue = 1240000.0,
        todayRevenue = 24500.0,
        monthRevenue = 325000.0,
        yearRevenue = 8750000.0,
        pendingApprovals = 23,
        pendingOrganizerApprovals = 8,
        pendingVendorApprovals = 12,
        pendingKYC = 3,
        openSupportTickets = 15,
        highPriorityTickets = 3,
        mediumPriorityTickets = 7,
        lowPriorityTickets = 5,
        systemHealthy = true,
        apiStatus = true,
        errorLogCount = 2
    )
}