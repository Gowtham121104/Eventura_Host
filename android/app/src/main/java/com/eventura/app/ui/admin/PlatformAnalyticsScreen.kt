package com.eventura.app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun PlatformAnalyticsScreen(
    onBackPressed: () -> Unit = {}
) {
    var selectedTimeRange by remember { mutableStateOf("Monthly") } // Daily, Weekly, Monthly, Yearly
    var selectedMetricTab by remember { mutableStateOf(0) } // 0: User Growth, 1: Event Metrics, 2: Financial, 3: Engagement
    
    val analyticsData = remember { getSampleAnalyticsData() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Platform Analytics",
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
            // Time Range Selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    ExposedDropdownMenuBox(
                        expanded = false,
                        onExpandedChange = { /* Handle dropdown */ }
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = selectedTimeRange,
                            onValueChange = { /* Handle value change */ },
                            label = { Text("Time Range") },
                            trailingIcon = {
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                            },
                            modifier = Modifier.width(150.dp)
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
            
            // Key Metrics Overview
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Active Users",
                        value = analyticsData.activeUsers.toString(),
                        subtitle = "This month",
                        icon = Icons.Filled.People,
                        color = AdminColors.Primary
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Events Created",
                        value = analyticsData.eventsCreated.toString(),
                        subtitle = "This month",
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
                        title = "Revenue Generated",
                        value = "₹${formatCurrency(analyticsData.revenueGenerated)}",
                        subtitle = "This month",
                        icon = Icons.Filled.AttachMoney,
                        color = AdminColors.Accent
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Engagement Rate",
                        value = "${analyticsData.engagementRate}%",
                        subtitle = "Avg. user interaction",
                        icon = Icons.Filled.ThumbUp,
                        color = AdminColors.Info
                    )
                }
            }
            
            // Detailed Metrics Tabs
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
                        // Tab Row
                        ScrollableTabRow(
                            selectedTabIndex = selectedMetricTab,
                            containerColor = AdminColors.Surface,
                            edgePadding = 0.dp
                        ) {
                            Tab(
                                selected = selectedMetricTab == 0,
                                onClick = { selectedMetricTab = 0 },
                                text = {
                                    Text(
                                        text = "User Growth",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selectedMetricTab == 0) AdminColors.Primary else AdminColors.TextSecondary
                                        )
                                    )
                                }
                            )
                            
                            Tab(
                                selected = selectedMetricTab == 1,
                                onClick = { selectedMetricTab = 1 },
                                text = {
                                    Text(
                                        text = "Event Metrics",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selectedMetricTab == 1) AdminColors.Primary else AdminColors.TextSecondary
                                        )
                                    )
                                }
                            )
                            
                            Tab(
                                selected = selectedMetricTab == 2,
                                onClick = { selectedMetricTab = 2 },
                                text = {
                                    Text(
                                        text = "Financial",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selectedMetricTab == 2) AdminColors.Primary else AdminColors.TextSecondary
                                        )
                                    )
                                }
                            )
                            
                            Tab(
                                selected = selectedMetricTab == 3,
                                onClick = { selectedMetricTab = 3 },
                                text = {
                                    Text(
                                        text = "Engagement",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selectedMetricTab == 3) AdminColors.Primary else AdminColors.TextSecondary
                                        )
                                    )
                                }
                            )
                        }
                        
                        // Chart Area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                                .padding(AdminDimensions.CardPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            // In a real app, this would be a chart component
                            // For now, we'll show a placeholder
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BarChart,
                                    contentDescription = null,
                                    tint = AdminColors.TextSecondary,
                                    modifier = Modifier.size(AdminDimensions.IconSizeExtraLarge)
                                )
                                Spacer(modifier = Modifier.height(AdminDimensions.SpaceSmall))
                                Text(
                                    text = "Analytics Chart Visualization",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = AdminColors.TextSecondary
                                    )
                                )
                                Text(
                                    text = "Would display interactive charts in a real implementation",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = AdminColors.TextSecondary
                                    ),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                        
                        // Tab Specific Content
                        when (selectedMetricTab) {
                            0 -> UserGrowthMetrics(analyticsData.userGrowthData)
                            1 -> EventMetrics(analyticsData.eventMetrics)
                            2 -> FinancialMetrics(analyticsData.financialMetrics)
                            3 -> EngagementMetrics(analyticsData.engagementMetrics)
                        }
                    }
                }
            }
            
            // Additional Insights
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = AdminColors.CardBackground
                    ),
                    shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AdminDimensions.CardPadding),
                        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
                    ) {
                        Text(
                            text = "Key Insights",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = AdminColors.TextPrimary
                            )
                        )
                        
                        analyticsData.keyInsights.forEach { insight ->
                            InsightItem(insight = insight)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserGrowthMetrics(data: UserGrowthData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AdminDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
    ) {
        Text(
            text = "User Growth Analysis",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Medium,
                color = AdminColors.TextPrimary
            )
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "New Users",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = data.newUsers.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Returning Users",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = data.returningUsers.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Churn Rate",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = "${data.churnRate}%",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = if (data.churnRate > 5) AdminColors.Danger else AdminColors.Success
                )
            )
        }
    }
}

@Composable
fun EventMetrics(metrics: EventMetricsData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AdminDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
    ) {
        Text(
            text = "Event Performance",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Medium,
                color = AdminColors.TextPrimary
            )
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Events Completed",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = metrics.eventsCompleted.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Avg. Event Duration",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = "${metrics.averageDuration} days",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Top Event Category",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = metrics.topCategory,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
        }
    }
}

@Composable
fun FinancialMetrics(metrics: FinancialMetricsData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AdminDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
    ) {
        Text(
            text = "Financial Performance",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Medium,
                color = AdminColors.TextPrimary
            )
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Total Revenue",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = "₹${formatCurrency(metrics.totalRevenue)}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Avg. Transaction Value",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = "₹${formatCurrency(metrics.averageTransactionValue)}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Payment Success Rate",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = "${metrics.paymentSuccessRate}%",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = if (metrics.paymentSuccessRate > 95) AdminColors.Success else AdminColors.Danger
                )
            )
        }
    }
}

@Composable
fun EngagementMetrics(metrics: EngagementMetricsData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AdminDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
    ) {
        Text(
            text = "User Engagement",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Medium,
                color = AdminColors.TextPrimary
            )
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Daily Active Users",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = metrics.dailyActiveUsers.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Monthly Active Users",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = metrics.monthlyActiveUsers.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Avg. Session Duration",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextSecondary
                )
            )
            Text(
                text = "${metrics.averageSessionDuration} min",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
        }
    }
}

@Composable
fun InsightItem(insight: KeyInsight) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = AdminColors.Background
        ),
        shape = RoundedCornerShape(AdminDimensions.CardCornerRadius),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AdminDimensions.CardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = when (insight.type) {
                            "positive" -> AdminColors.Success.copy(alpha = 0.1f)
                            "negative" -> AdminColors.Danger.copy(alpha = 0.1f)
                            else -> AdminColors.Info.copy(alpha = 0.1f)
                        },
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (insight.type) {
                        "positive" -> Icons.Filled.TrendingUp
                        "negative" -> Icons.Filled.TrendingDown
                        else -> Icons.Filled.Info
                    },
                    contentDescription = null,
                    tint = when (insight.type) {
                        "positive" -> AdminColors.Success
                        "negative" -> AdminColors.Danger
                        else -> AdminColors.Info
                    },
                    modifier = Modifier.size(AdminDimensions.IconSizeMedium)
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceMedium))
            
            Column {
                Text(
                    text = insight.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = AdminColors.TextPrimary
                    )
                )
                Text(
                    text = insight.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = AdminColors.TextSecondary
                    )
                )
            }
        }
    }
}

// Data Models
data class AnalyticsData(
    val activeUsers: Int,
    val eventsCreated: Int,
    val revenueGenerated: Double,
    val engagementRate: Int,
    val userGrowthData: UserGrowthData,
    val eventMetrics: EventMetricsData,
    val financialMetrics: FinancialMetricsData,
    val engagementMetrics: EngagementMetricsData,
    val keyInsights: List<KeyInsight>
)

data class UserGrowthData(
    val newUsers: Int,
    val returningUsers: Int,
    val churnRate: Double
)

data class EventMetricsData(
    val eventsCompleted: Int,
    val averageDuration: Int,
    val topCategory: String
)

data class FinancialMetricsData(
    val totalRevenue: Double,
    val averageTransactionValue: Double,
    val paymentSuccessRate: Double
)

data class EngagementMetricsData(
    val dailyActiveUsers: Int,
    val monthlyActiveUsers: Int,
    val averageSessionDuration: Int
)

data class KeyInsight(
    val type: String, // positive, negative, neutral
    val title: String,
    val description: String
)

// Sample Data
fun getSampleAnalyticsData(): AnalyticsData {
    return AnalyticsData(
        activeUsers = 1240,
        eventsCreated = 42,
        revenueGenerated = 2450000.0,
        engagementRate = 68,
        userGrowthData = UserGrowthData(
            newUsers = 185,
            returningUsers = 875,
            churnRate = 3.2
        ),
        eventMetrics = EventMetricsData(
            eventsCompleted = 38,
            averageDuration = 3,
            topCategory = "Corporate"
        ),
        financialMetrics = FinancialMetricsData(
            totalRevenue = 2450000.0,
            averageTransactionValue = 58333.0,
            paymentSuccessRate = 97.5
        ),
        engagementMetrics = EngagementMetricsData(
            dailyActiveUsers = 325,
            monthlyActiveUsers = 1240,
            averageSessionDuration = 12
        ),
        keyInsights = listOf(
            KeyInsight(
                type = "positive",
                title = "User Growth Surge",
                description = "25% increase in new user registrations this month"
            ),
            KeyInsight(
                type = "positive",
                title = "High Engagement",
                description = "Engagement rate increased by 8% compared to last month"
            ),
            KeyInsight(
                type = "negative",
                title = "Payment Issues",
                description = "3% of transactions failed due to gateway timeouts"
            )
        )
    )
}
