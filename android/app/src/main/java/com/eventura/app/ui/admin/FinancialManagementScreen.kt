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
fun FinancialManagementScreen(
    onBackPressed: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) } // 0: Revenue, 1: Payouts, 2: Refunds
    
    val financialStats = remember { getSampleFinancialStats() }
    val payouts = remember { getSamplePayouts() }
    val refunds = remember { getSampleRefunds() }
    
    val filteredPayouts = payouts.filter { payout ->
        searchQuery.isEmpty() || 
        payout.organizer.contains(searchQuery, ignoreCase = true) ||
        payout.vendor.contains(searchQuery, ignoreCase = true)
    }
    
    val filteredRefunds = refunds.filter { refund ->
        searchQuery.isEmpty() || 
        refund.client.contains(searchQuery, ignoreCase = true) ||
        refund.eventTitle.contains(searchQuery, ignoreCase = true)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Financial Management",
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
            // Financial Overview Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Total Revenue",
                        value = "₹${formatCurrency(financialStats.totalRevenue)}",
                        subtitle = "Platform earnings",
                        icon = Icons.Filled.CurrencyRupee,
                        color = AdminColors.Success
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Pending Payouts",
                        value = "₹${formatCurrency(financialStats.pendingPayouts)}",
                        subtitle = "Awaiting processing",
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
                        title = "Completed Payouts",
                        value = "₹${formatCurrency(financialStats.completedPayouts)}",
                        subtitle = "Successfully paid",
                        icon = Icons.Filled.CheckCircle,
                        color = AdminColors.Info
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Refund Requests",
                        value = financialStats.refundRequests.toString(),
                        subtitle = "Pending approval",
                        icon = Icons.Filled.Reply,
                        color = AdminColors.Danger
                    )
                }
            }
            
            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search...") },
                    placeholder = { Text("Search by name or event") },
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
                                    text = "Revenue Overview",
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
                                    text = "Payout Requests",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (selectedTab == 1) AdminColors.Primary else AdminColors.TextSecondary
                                    )
                                )
                            }
                        )
                        
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = {
                                Text(
                                    text = "Refund Requests",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (selectedTab == 2) AdminColors.Primary else AdminColors.TextSecondary
                                    )
                                )
                            }
                        )
                    }
                    
                    // Tab Content
                    when (selectedTab) {
                        0 -> RevenueOverviewTab(financialStats)
                        1 -> PayoutRequestsTab(filteredPayouts)
                        2 -> RefundRequestsTab(filteredRefunds)
                    }
                }
            }
        }
    }
}

@Composable
fun RevenueOverviewTab(stats: FinancialStats) {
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
                text = "Revenue Distribution",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = AdminColors.TextPrimary
                )
            )
            
            // Revenue Breakdown
            Column(
                verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
            ) {
                RevenueItem(
                    label = "Commission Earnings",
                    value = "₹${formatCurrency(stats.commissionEarnings)}",
                    percentage = stats.commissionPercentage,
                    color = AdminColors.Primary
                )
                
                RevenueItem(
                    label = "Subscription Fees",
                    value = "₹${formatCurrency(stats.subscriptionFees)}",
                    percentage = stats.subscriptionPercentage,
                    color = AdminColors.Secondary
                )
                
                RevenueItem(
                    label = "Premium Features",
                    value = "₹${formatCurrency(stats.premiumFeatures)}",
                    percentage = stats.premiumPercentage,
                    color = AdminColors.Accent
                )
                
                RevenueItem(
                    label = "Advertising Revenue",
                    value = "₹${formatCurrency(stats.advertisingRevenue)}",
                    percentage = stats.advertisingPercentage,
                    color = AdminColors.Info
                )
            }
        }
    }
}

@Composable
fun RevenueItem(
    label: String,
    value: String,
    percentage: Double,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextPrimary
            )
        )
        
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = AdminColors.TextPrimary
            )
        )
    }
    
    Spacer(modifier = Modifier.height(AdminDimensions.SpaceExtraSmall))
    
    LinearProgressIndicator(
        progress = { (percentage / 100).toFloat() },
        color = color,
        trackColor = AdminColors.Divider,
        modifier = Modifier.fillMaxWidth()
    )
    
    Text(
        text = "$percentage%",
        style = MaterialTheme.typography.bodySmall.copy(
            color = AdminColors.TextSecondary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = AdminDimensions.SpaceExtraSmall),
        textAlign = androidx.compose.ui.text.style.TextAlign.End
    )
}

@Composable
fun PayoutRequestsTab(payouts: List<Payout>) {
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
                    text = "Recipient",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Amount",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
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
            
            // Payout Rows
            if (payouts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AdminDimensions.SpaceLarge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No payout requests found",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                }
            } else {
                payouts.forEachIndexed { index, payout ->
                    PayoutRow(payout = payout)
                    if (index < payouts.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
    }
}

@Composable
fun PayoutRow(payout: Payout) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Recipient Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = if (payout.recipientType == "Organizer") payout.organizer else payout.vendor,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = payout.recipientType,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Amount
        Text(
            text = "₹${formatCurrency(payout.amount)}",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = AdminColors.TextPrimary
            ),
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
        
        // Status
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val (statusColor, statusText) = when (payout.status) {
                "Pending" -> AdminColors.Warning to "Pending"
                "Processing" -> AdminColors.Info to "Processing"
                "Completed" -> AdminColors.Success to "Completed"
                "Failed" -> AdminColors.Danger to "Failed"
                else -> AdminColors.TextSecondary to payout.status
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
                onClick = { /* Handle process payout */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Process",
                    tint = AdminColors.Success
                )
            }
        }
    }
}

@Composable
fun RefundRequestsTab(refunds: List<Refund>) {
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
                    text = "Client",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Event",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = "Amount",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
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
            
            // Refund Rows
            if (refunds.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AdminDimensions.SpaceLarge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No refund requests found",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                }
            } else {
                refunds.forEachIndexed { index, refund ->
                    RefundRow(refund = refund)
                    if (index < refunds.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
    }
}

@Composable
fun RefundRow(refund: Refund) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Client Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = refund.client,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = refund.clientEmail,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Event
        Text(
            text = refund.eventTitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Amount
        Text(
            text = "₹${formatCurrency(refund.amount)}",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = AdminColors.TextPrimary
            ),
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
        
        // Status
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val (statusColor, statusText) = when (refund.status) {
                "Pending" -> AdminColors.Warning to "Pending"
                "Approved" -> AdminColors.Info to "Approved"
                "Processing" -> AdminColors.Primary to "Processing"
                "Completed" -> AdminColors.Success to "Completed"
                "Rejected" -> AdminColors.Danger to "Rejected"
                else -> AdminColors.TextSecondary to refund.status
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
                onClick = { /* Handle approve refund */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Approve",
                    tint = AdminColors.Success
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle reject refund */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Reject",
                    tint = AdminColors.Danger
                )
            }
        }
    }
}

// Data Models
data class FinancialStats(
    val totalRevenue: Double,
    val pendingPayouts: Double,
    val completedPayouts: Double,
    val refundRequests: Int,
    val commissionEarnings: Double,
    val subscriptionFees: Double,
    val premiumFeatures: Double,
    val advertisingRevenue: Double,
    val commissionPercentage: Double,
    val subscriptionPercentage: Double,
    val premiumPercentage: Double,
    val advertisingPercentage: Double
)

data class Payout(
    val id: String,
    val recipientType: String, // Organizer or Vendor
    val organizer: String = "",
    val vendor: String = "",
    val amount: Double,
    val status: String, // Pending, Processing, Completed, Failed
    val requestDate: String,
    val completionDate: String? = null
)

data class Refund(
    val id: String,
    val client: String,
    val clientEmail: String,
    val eventTitle: String,
    val amount: Double,
    val status: String, // Pending, Approved, Processing, Completed, Rejected
    val requestDate: String,
    val reason: String
)

// Sample Data
fun getSampleFinancialStats(): FinancialStats {
    return FinancialStats(
        totalRevenue = 12500000.0,
        pendingPayouts = 2450000.0,
        completedPayouts = 8750000.0,
        refundRequests = 12,
        commissionEarnings = 3250000.0,
        subscriptionFees = 1850000.0,
        premiumFeatures = 1200000.0,
        advertisingRevenue = 6200000.0,
        commissionPercentage = 26.0,
        subscriptionPercentage = 14.8,
        premiumPercentage = 9.6,
        advertisingPercentage = 49.6
    )
}

fun getSamplePayouts(): List<Payout> {
    return listOf(
        Payout(
            id = "PAYOUT-001",
            recipientType = "Organizer",
            organizer = "EventCraft Solutions",
            amount = 45000.0,
            status = "Pending",
            requestDate = "2024-05-15"
        ),
        Payout(
            id = "PAYOUT-002",
            recipientType = "Vendor",
            vendor = "Elite Catering Co.",
            amount = 28500.0,
            status = "Processing",
            requestDate = "2024-05-12",
            completionDate = "2024-05-14"
        ),
        Payout(
            id = "PAYOUT-003",
            recipientType = "Organizer",
            organizer = "Royal Events",
            amount = 62500.0,
            status = "Completed",
            requestDate = "2024-05-10",
            completionDate = "2024-05-11"
        ),
        Payout(
            id = "PAYOUT-004",
            recipientType = "Vendor",
            vendor = "Royal Decorators",
            amount = 18750.0,
            status = "Failed",
            requestDate = "2024-05-08"
        ),
        Payout(
            id = "PAYOUT-005",
            recipientType = "Organizer",
            organizer = "SoundWave Productions",
            amount = 85000.0,
            status = "Pending",
            requestDate = "2024-05-18"
        )
    )
}

fun getSampleRefunds(): List<Refund> {
    return listOf(
        Refund(
            id = "REFUND-001",
            client = "Mr. & Mrs. Sharma",
            clientEmail = "sharma.family@example.com",
            eventTitle = "Wedding Anniversary Celebration",
            amount = 50000.0,
            status = "Pending",
            requestDate = "2024-05-16",
            reason = "Vendor did not show up"
        ),
        Refund(
            id = "REFUND-002",
            client = "TechCorp Inc.",
            clientEmail = "accounts@techcorp.com",
            eventTitle = "Product Launch Conference",
            amount = 125000.0,
            status = "Approved",
            requestDate = "2024-05-14",
            reason = "Venue issues caused cancellation"
        ),
        Refund(
            id = "REFUND-003",
            client = "City Council",
            clientEmail = "events@city.gov.in",
            eventTitle = "Music Festival",
            amount = 75000.0,
            status = "Completed",
            requestDate = "2024-05-10",
            reason = "Weather caused early termination"
        ),
        Refund(
            id = "REFUND-004",
            client = "Helping Hands NGO",
            clientEmail = "finance@helpinghands.org",
            eventTitle = "Charity Fundraising Dinner",
            amount = 30000.0,
            status = "Rejected",
            requestDate = "2024-05-05",
            reason = "Event completed successfully"
        )
    )
}
